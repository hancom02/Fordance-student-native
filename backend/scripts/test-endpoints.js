const http = require('http');

async function runTests() {
  const { execSync } = require('child_process');
  console.log('Compiling backend TypeScript...');
  execSync('npx tsc', { cwd: __dirname + '/..', stdio: 'inherit' });

  // 0. Unit checks on pagination utils
  const {
    parsePaginationParams,
    parseCsvParam,
    buildPaginationMeta,
  } = require('../dist/utils/pagination');

  const p0 = parsePaginationParams({ page: '0', limit: '999' });
  if (p0.page !== 1 || p0.limit !== 50 || p0.from !== 0 || p0.to !== 49) {
    throw new Error(`Pagination clamping failed: ${JSON.stringify(p0)}`);
  }
  const m0 = buildPaginationMeta(1, 10, 0);
  if (m0.hasMore !== false || m0.total !== 0) {
    throw new Error(`Pagination meta total=0 failed: ${JSON.stringify(m0)}`);
  }
  const mExact = buildPaginationMeta(2, 10, 20);
  if (mExact.hasMore !== false) {
    throw new Error(`Pagination exact boundary failed: ${JSON.stringify(mExact)}`);
  }
  const mMore = buildPaginationMeta(1, 10, 21);
  if (mMore.hasMore !== true) {
    throw new Error(`Pagination hasMore=true failed: ${JSON.stringify(mMore)}`);
  }
  const csv = parseCsvParam('beginner, intermediate , ,advanced');
  if (csv.length !== 3 || csv[1] !== 'intermediate') {
    throw new Error(`parseCsvParam failed: ${JSON.stringify(csv)}`);
  }
  console.log('✓ Pagination utility unit checks passed');

  process.env.NODE_ENV = 'test';
  const app = require('../dist/server').default;
  const server = app.listen(0);
  const port = server.address().port;
  const baseUrl = `http://localhost:${port}`;
  console.log(`Test server running at ${baseUrl}`);

  function fetchUrl(path, options = {}) {
    return new Promise((resolve, reject) => {
      const url = new URL(path, baseUrl);
      const isRawBody = Buffer.isBuffer(options.rawBody);
      const headers = {
        ...(isRawBody ? {} : { 'Content-Type': 'application/json' }),
        ...(options.headers || {}),
      };

      const req = http.request(
        url,
        {
          method: options.method || 'GET',
          headers,
        },
        (res) => {
          let data = '';
          res.on('data', (chunk) => (data += chunk));
          res.on('end', () => {
            try {
              resolve({ status: res.statusCode, data: JSON.parse(data) });
            } catch (e) {
              resolve({ status: res.statusCode, raw: data });
            }
          });
        }
      );
      req.on('error', reject);
      if (isRawBody) {
        req.write(options.rawBody);
      } else if (options.body) {
        req.write(JSON.stringify(options.body));
      }
      req.end();
    });
  }

  function assertPaginationShape(res, label, expectedLimit) {
    const pg = res.data && res.data.pagination;
    if (
      !pg ||
      typeof pg.page !== 'number' ||
      typeof pg.limit !== 'number' ||
      typeof pg.total !== 'number' ||
      typeof pg.hasMore !== 'boolean'
    ) {
      throw new Error(`${label} missing valid pagination metadata: ${JSON.stringify(res.data)}`);
    }
    if (expectedLimit && (pg.limit !== expectedLimit || res.data.data.length > expectedLimit)) {
      throw new Error(`${label} limit mismatch: ${JSON.stringify(res.data)}`);
    }
  }

  try {
    // 1. Health check
    const health = await fetchUrl('/health');
    if (health.status !== 200 || health.data.status !== 'ok') {
      throw new Error(`Health check failed: ${JSON.stringify(health)}`);
    }
    console.log('✓ Health check passed');

    // 2. Discover feeds with preview limit
    const feeds = await fetchUrl('/api/v1/discover/feeds?limit=3');
    if (
      feeds.status !== 200 ||
      !feeds.data.success ||
      !Array.isArray(feeds.data.data.featured) ||
      feeds.data.data.featured.length > 3 ||
      feeds.data.data.classes.length > 3
    ) {
      throw new Error(`Discover feeds limit=3 failed: ${JSON.stringify(feeds)}`);
    }
    console.log(
      `✓ Discover feeds (limit=3) passed: ${feeds.data.data.featured.length} featured, ${feeds.data.data.classes.length} classes`
    );

    // 3. Catalog sessions paginated + multi-filter
    const catSessions = await fetchUrl('/api/v1/catalog/sessions?page=1&limit=2');
    if (catSessions.status !== 200 || !catSessions.data.success || !Array.isArray(catSessions.data.data)) {
      throw new Error(`Catalog sessions failed: ${JSON.stringify(catSessions)}`);
    }
    assertPaginationShape(catSessions, 'Catalog sessions', 2);
    console.log(
      `✓ Catalog sessions paginated passed: ${catSessions.data.data.length}/${catSessions.data.pagination.total} (hasMore=${catSessions.data.pagination.hasMore})`
    );

    const catMultiFilter = await fetchUrl('/api/v1/catalog/sessions?page=1&limit=5&level=beginner,intermediate');
    if (catMultiFilter.status !== 200 || !catMultiFilter.data.success) {
      throw new Error(`Catalog multi-filter failed: ${JSON.stringify(catMultiFilter)}`);
    }
    assertPaginationShape(catMultiFilter, 'Catalog multi-filter', 5);
    console.log(`✓ Catalog sessions multi-filter passed: ${catMultiFilter.data.pagination.total} total`);

    // 4. Catalog classes paginated
    const catClasses = await fetchUrl('/api/v1/catalog/classes?page=1&limit=2');
    if (catClasses.status !== 200 || !catClasses.data.success || !Array.isArray(catClasses.data.data)) {
      throw new Error(`Catalog classes failed: ${JSON.stringify(catClasses)}`);
    }
    assertPaginationShape(catClasses, 'Catalog classes', 2);
    console.log(
      `✓ Catalog classes paginated passed: ${catClasses.data.data.length}/${catClasses.data.pagination.total}`
    );

    // 5. Catalog instructors paginated
    const instructors = await fetchUrl('/api/v1/catalog/instructors?page=1&limit=2');
    if (instructors.status !== 200 || !instructors.data.success || !Array.isArray(instructors.data.data)) {
      throw new Error(`Catalog instructors failed: ${JSON.stringify(instructors)}`);
    }
    assertPaginationShape(instructors, 'Catalog instructors', 2);
    console.log(
      `✓ Catalog instructors paginated passed: ${instructors.data.data.length}/${instructors.data.pagination.total}`
    );

    // 6. Instructor Detail & Paginated Sessions/Classes + 404 check
    if (instructors.data.data.length > 0) {
      const sampleInstructorId = instructors.data.data[0].id;
      const instDetail = await fetchUrl(`/api/v1/instructors/${sampleInstructorId}`);
      if (
        instDetail.status !== 200 ||
        !instDetail.data.success ||
        instDetail.data.data.id !== sampleInstructorId ||
        typeof instDetail.data.data.sessions_count !== 'number' ||
        typeof instDetail.data.data.classes_count !== 'number'
      ) {
        throw new Error(`Instructor detail failed: ${JSON.stringify(instDetail)}`);
      }
      console.log(
        `✓ Instructor detail passed: "${instDetail.data.data.name || instDetail.data.data.username}" (${instDetail.data.data.sessions_count} sessions, ${instDetail.data.data.classes_count} classes)`
      );

      const instSessions = await fetchUrl(`/api/v1/instructors/${sampleInstructorId}/sessions?page=1&limit=2`);
      if (instSessions.status !== 200 || !instSessions.data.success) {
        throw new Error(`Instructor sessions failed: ${JSON.stringify(instSessions)}`);
      }
      assertPaginationShape(instSessions, 'Instructor sessions', 2);
      console.log(`✓ Instructor sessions paginated passed: ${instSessions.data.pagination.total} total`);

      const instClasses = await fetchUrl(`/api/v1/instructors/${sampleInstructorId}/classes?page=1&limit=2`);
      if (instClasses.status !== 200 || !instClasses.data.success) {
        throw new Error(`Instructor classes failed: ${JSON.stringify(instClasses)}`);
      }
      assertPaginationShape(instClasses, 'Instructor classes', 2);
      console.log(`✓ Instructor classes paginated passed: ${instClasses.data.pagination.total} total`);
    }

    const unknownInstructor = await fetchUrl('/api/v1/instructors/not-a-valid-uuid');
    if (unknownInstructor.status !== 404 || unknownInstructor.data.success !== false) {
      throw new Error(`Unknown instructor 404 check failed: ${JSON.stringify(unknownInstructor)}`);
    }
    console.log('✓ Unknown instructor returned 404 properly');

    // 7. Session & Class Detail
    if (catSessions.data.data.length > 0) {
      const sampleSessionId = catSessions.data.data[0].id;
      const sessionDetail = await fetchUrl(`/api/v1/sessions/${sampleSessionId}`);
      if (sessionDetail.status !== 200 || !sessionDetail.data.success || !sessionDetail.data.data.id) {
        throw new Error(`Session detail failed: ${JSON.stringify(sessionDetail)}`);
      }
      console.log(`✓ Session detail passed: "${sessionDetail.data.data.session_name}"`);
    }

    if (catClasses.data.data.length > 0) {
      const sampleClassId = catClasses.data.data[0].id;
      const classDetail = await fetchUrl(`/api/v1/classes/${sampleClassId}`);
      if (classDetail.status !== 200 || !classDetail.data.success || !classDetail.data.data.id) {
        throw new Error(`Class detail failed: ${JSON.stringify(classDetail)}`);
      }
      console.log(`✓ Class detail passed: "${classDetail.data.data.class_name}"`);
    }

    // 8. Protected user endpoints reject unauthenticated requests with 401
    for (const [method, path] of [
      ['GET', '/api/v1/users/me'],
      ['PATCH', '/api/v1/users/me'],
      ['POST', '/api/v1/users/me/avatar'],
      ['GET', '/api/v1/users/me/joined-sessions'],
      ['GET', '/api/v1/users/me/favourite-sessions'],
    ]) {
      const res = await fetchUrl(path, { method });
      if (res.status !== 401) {
        throw new Error(`Expected 401 for unauthenticated ${method} ${path}, got ${res.status}`);
      }
    }
    console.log('✓ Protected /api/v1/users/me/* endpoints reject unauthenticated access with 401');

    // 9. Auth invalid login
    const invalidLogin = await fetchUrl('/api/v1/auth/login', {
      method: 'POST',
      body: { email: 'nonexistent@fordance.com', password: 'wrongpassword' },
    });
    if (invalidLogin.status !== 401 || invalidLogin.data.success !== false) {
      throw new Error(`Invalid login check failed: ${JSON.stringify(invalidLogin)}`);
    }
    console.log('✓ Auth invalid login rejected properly with 401');

    // 10. Optional authenticated user tests if TEST_EMAIL & TEST_PASSWORD are provided
    if (process.env.TEST_EMAIL && process.env.TEST_PASSWORD) {
      const loginRes = await fetchUrl('/api/v1/auth/login', {
        method: 'POST',
        body: { email: process.env.TEST_EMAIL, password: process.env.TEST_PASSWORD },
      });
      if (loginRes.status === 200 && loginRes.data.data?.token) {
        const authHeader = { Authorization: `Bearer ${loginRes.data.data.token}` };
        const me = await fetchUrl('/api/v1/users/me', { headers: authHeader });
        if (me.status !== 200 || !me.data.success) {
          throw new Error(`GET /users/me failed: ${JSON.stringify(me)}`);
        }
        const emptyName = await fetchUrl('/api/v1/users/me', {
          method: 'PATCH',
          headers: authHeader,
          body: { name: '   ' },
        });
        if (emptyName.status !== 400) {
          throw new Error(`PATCH /users/me empty name should return 400, got ${emptyName.status}`);
        }
        const joined = await fetchUrl('/api/v1/users/me/joined-sessions?page=1&limit=5', {
          headers: authHeader,
        });
        assertPaginationShape(joined, 'User joined sessions', 5);
        const favs = await fetchUrl('/api/v1/users/me/favourite-sessions?page=1&limit=5', {
          headers: authHeader,
        });
        assertPaginationShape(favs, 'User favourite sessions', 5);
        console.log('✓ Authenticated /users/me, joined-sessions & favourite-sessions passed');
      }
    }

    console.log('\n=============================================');
    console.log('ALL BACKEND REST API ENDPOINT TESTS PASSED!');
    console.log('=============================================\n');
    server.close();
    process.exit(0);
  } catch (error) {
    console.error('Test execution error:', error);
    server.close();
    process.exit(1);
  }
}

runTests();
