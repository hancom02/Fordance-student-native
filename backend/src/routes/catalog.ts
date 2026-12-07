import { Router, Request, Response } from 'express';
import { supabase } from '../config/supabase';
import {
  buildPaginationMeta,
  parseCsvParam,
  parsePaginationParams,
} from '../utils/pagination';

const router = Router();

// GET /api/v1/catalog/sessions
router.get('/sessions', async (req: Request, res: Response) => {
  try {
    const { q, level, genre, instructor_id } = req.query;
    const { page, limit, from, to } = parsePaginationParams(
      req.query as Record<string, unknown>
    );

    const levels = parseCsvParam(level);
    const genres = parseCsvParam(genre);
    const instructorIds = parseCsvParam(instructor_id);

    let query = supabase
      .from('sessions')
      .select('*', { count: 'exact' })
      .neq('status', 'deleted');

    if (levels.length === 1) {
      query = query.eq('level', levels[0]);
    } else if (levels.length > 1) {
      query = query.in('level', levels);
    }

    if (genres.length === 1) {
      query = query.eq('genre', genres[0]);
    } else if (genres.length > 1) {
      query = query.in('genre', genres);
    }

    if (instructorIds.length === 1) {
      query = query.eq('instructor_id', instructorIds[0]);
    } else if (instructorIds.length > 1) {
      query = query.in('instructor_id', instructorIds);
    }

    if (q && typeof q === 'string' && q.trim().length > 0) {
      query = query.ilike('session_name', `%${q.trim()}%`);
    }

    const { data, count, error } = await query
      .order('created_at', { ascending: false })
      .order('id', { ascending: false })
      .range(from, to);

    if (error) throw error;

    res.json({
      success: true,
      data: data || [],
      pagination: buildPaginationMeta(page, limit, count ?? 0),
    });
  } catch (err: any) {
    res.status(500).json({
      success: false,
      message: err.message || 'Failed to search sessions.',
    });
  }
});

// GET /api/v1/catalog/classes
router.get('/classes', async (req: Request, res: Response) => {
  try {
    const { q, level, genre, instructor_id } = req.query;
    const { page, limit, from, to } = parsePaginationParams(
      req.query as Record<string, unknown>
    );

    const levels = parseCsvParam(level);
    const genres = parseCsvParam(genre);
    const instructorIds = parseCsvParam(instructor_id);

    let query = supabase.from('classes').select('*', { count: 'exact' });

    if (levels.length === 1) {
      query = query.eq('level', levels[0]);
    } else if (levels.length > 1) {
      query = query.in('level', levels);
    }

    if (genres.length === 1) {
      query = query.eq('genre', genres[0]);
    } else if (genres.length > 1) {
      query = query.in('genre', genres);
    }

    if (instructorIds.length === 1) {
      query = query.eq('instructor_id', instructorIds[0]);
    } else if (instructorIds.length > 1) {
      query = query.in('instructor_id', instructorIds);
    }

    if (q && typeof q === 'string' && q.trim().length > 0) {
      query = query.ilike('class_name', `%${q.trim()}%`);
    }

    const { data, count, error } = await query
      .order('id', { ascending: false })
      .range(from, to);

    if (error) throw error;

    res.json({
      success: true,
      data: data || [],
      pagination: buildPaginationMeta(page, limit, count ?? 0),
    });
  } catch (err: any) {
    res.status(500).json({
      success: false,
      message: err.message || 'Failed to search classes.',
    });
  }
});

// GET /api/v1/catalog/instructors
router.get('/instructors', async (req: Request, res: Response) => {
  try {
    const { q } = req.query;
    const { page, limit, from, to } = parsePaginationParams(
      req.query as Record<string, unknown>
    );

    let query = supabase
      .from('users')
      .select('id, name, username, avatar_url, prize, introduce, role, active', {
        count: 'exact',
      })
      .eq('role', 'instructor');

    if (q && typeof q === 'string' && q.trim().length > 0) {
      const sanitized = q.trim().replace(/[,()]/g, '');
      if (sanitized.length > 0) {
        query = query.or(`name.ilike.%${sanitized}%,username.ilike.%${sanitized}%`);
      }
    }

    const { data, count, error } = await query
      .order('name', { ascending: true })
      .order('id', { ascending: true })
      .range(from, to);

    if (error) throw error;

    res.json({
      success: true,
      data: data || [],
      pagination: buildPaginationMeta(page, limit, count ?? 0),
    });
  } catch (err: any) {
    res.status(500).json({
      success: false,
      message: err.message || 'Failed to fetch instructors.',
    });
  }
});

export default router;
