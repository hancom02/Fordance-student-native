import { Router, Response } from 'express';
import { getSupabaseClient } from '../config/supabase';
import { optionalAuth, AuthenticatedRequest } from '../middleware/auth';
import { parseLimitParam } from '../utils/pagination';

const router = Router();

// GET /api/v1/discover/feeds
router.get('/feeds', optionalAuth, async (req: AuthenticatedRequest, res: Response) => {
  try {
    const client = getSupabaseClient(req.token);
    const userId = req.user?.id;
    const previewLimit = parseLimitParam(req.query.limit, 10, 20);

    // 1. Featured Sessions
    const { data: featured, error: featuredErr } = await client
      .from('sessions')
      .select('*')
      .neq('status', 'rejected')
      .neq('status', 'waiting')
      .neq('status', 'deleted')
      .order('created_at', { ascending: false })
      .order('id', { ascending: false })
      .limit(previewLimit);

    if (featuredErr) throw featuredErr;

    // 2. Classes
    const { data: classes, error: classesErr } = await client
      .from('classes')
      .select('*')
      .order('id', { ascending: false })
      .limit(previewLimit);

    if (classesErr) throw classesErr;

    // 3. Joined Sessions (if user authenticated)
    let joined: any[] = [];
    if (userId) {
      const { data: joinRows } = await client
        .from('users_sessions_joined')
        .select('created_at, session:sessions!inner(*)')
        .eq('user_id', userId)
        .order('created_at', { ascending: false })
        .limit(previewLimit);

      if (joinRows && joinRows.length > 0) {
        joined = joinRows.map((row: any) => row.session).filter(Boolean);
      }
    }

    // 4. Favourite Sessions (if user authenticated)
    let favourites: any[] = [];
    if (userId) {
      const { data: favRows } = await client
        .from('users_sessions_favourite')
        .select('session_id, session:sessions!inner(*)')
        .eq('user_id', userId)
        .neq('is_favourite', false)
        .order('session_id', { ascending: false })
        .limit(previewLimit);

      if (favRows && favRows.length > 0) {
        favourites = favRows.map((row: any) => row.session).filter(Boolean);
      }
    }

    res.json({
      success: true,
      data: {
        featured: featured || [],
        joined,
        classes: classes || [],
        favourites,
      },
    });
  } catch (err: any) {
    res.status(500).json({ success: false, message: err.message || 'Failed to load feeds.' });
  }
});

export default router;
