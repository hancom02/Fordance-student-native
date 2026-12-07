import { Router, Request, Response } from 'express';
import { supabase } from '../config/supabase';
import {
  buildPaginationMeta,
  parsePaginationParams,
} from '../utils/pagination';

const router = Router();

// GET /api/v1/instructors/:id
router.get('/:id', async (req: Request, res: Response) => {
  try {
    const { id } = req.params;

    const { data: instructor, error } = await supabase
      .from('users')
      .select('id, name, username, avatar_url, prize, introduce, role, active')
      .eq('id', id)
      .eq('role', 'instructor')
      .maybeSingle();

    if (error) {
      if (error.code === '22P02') {
        res.status(404).json({ success: false, message: 'Instructor not found.' });
        return;
      }
      throw error;
    }

    if (!instructor) {
      res.status(404).json({ success: false, message: 'Instructor not found.' });
      return;
    }

    const [sessionsCountRes, classesCountRes] = await Promise.all([
      supabase
        .from('sessions')
        .select('id', { count: 'exact', head: true })
        .eq('instructor_id', id)
        .neq('status', 'deleted'),
      supabase
        .from('classes')
        .select('id', { count: 'exact', head: true })
        .eq('instructor_id', id),
    ]);

    res.json({
      success: true,
      data: {
        ...instructor,
        sessions_count: sessionsCountRes.count ?? 0,
        classes_count: classesCountRes.count ?? 0,
      },
    });
  } catch (err: any) {
    res.status(500).json({
      success: false,
      message: err.message || 'Failed to fetch instructor profile.',
    });
  }
});

// GET /api/v1/instructors/:id/sessions
router.get('/:id/sessions', async (req: Request, res: Response) => {
  try {
    const { id } = req.params;
    const { page, limit, from, to } = parsePaginationParams(
      req.query as Record<string, unknown>
    );

    const { data, count, error } = await supabase
      .from('sessions')
      .select('*', { count: 'exact' })
      .eq('instructor_id', id)
      .neq('status', 'deleted')
      .order('created_at', { ascending: false })
      .order('id', { ascending: false })
      .range(from, to);

    if (error) {
      if (error.code === '22P02') {
        res.status(404).json({ success: false, message: 'Instructor not found.' });
        return;
      }
      throw error;
    }

    res.json({
      success: true,
      data: data || [],
      pagination: buildPaginationMeta(page, limit, count ?? 0),
    });
  } catch (err: any) {
    res.status(500).json({
      success: false,
      message: err.message || 'Failed to fetch instructor sessions.',
    });
  }
});

// GET /api/v1/instructors/:id/classes
router.get('/:id/classes', async (req: Request, res: Response) => {
  try {
    const { id } = req.params;
    const { page, limit, from, to } = parsePaginationParams(
      req.query as Record<string, unknown>
    );

    const { data, count, error } = await supabase
      .from('classes')
      .select('*', { count: 'exact' })
      .eq('instructor_id', id)
      .order('id', { ascending: false })
      .range(from, to);

    if (error) {
      if (error.code === '22P02') {
        res.status(404).json({ success: false, message: 'Instructor not found.' });
        return;
      }
      throw error;
    }

    res.json({
      success: true,
      data: data || [],
      pagination: buildPaginationMeta(page, limit, count ?? 0),
    });
  } catch (err: any) {
    res.status(500).json({
      success: false,
      message: err.message || 'Failed to fetch instructor classes.',
    });
  }
});

export default router;
