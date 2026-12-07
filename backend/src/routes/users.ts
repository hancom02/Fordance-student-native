import { Router, Response } from 'express';
import multer from 'multer';
import { getSupabaseClient } from '../config/supabase';
import { requireAuth, AuthenticatedRequest } from '../middleware/auth';
import {
  buildPaginationMeta,
  parsePaginationParams,
} from '../utils/pagination';

const router = Router();

const MAX_AVATAR_BYTES = 5 * 1024 * 1024; // 5 MB
const ALLOWED_MIME_TO_EXT: Record<string, string> = {
  'image/jpeg': 'jpg',
  'image/jpg': 'jpg',
  'image/png': 'png',
  'image/webp': 'webp',
};

const avatarUpload = multer({
  storage: multer.memoryStorage(),
  limits: { fileSize: MAX_AVATAR_BYTES },
  fileFilter: (_req, file, cb) => {
    if (ALLOWED_MIME_TO_EXT[file.mimetype]) {
      cb(null, true);
    } else {
      cb(new Error('INVALID_MIME_TYPE'));
    }
  },
});

const IMAGE_BUCKET = process.env.SUPABASE_IMAGE_BUCKET || 'images';

// GET /api/v1/users/me
router.get('/me', requireAuth, async (req: AuthenticatedRequest, res: Response) => {
  try {
    const userId = req.user?.id;
    if (!userId) {
      res.status(401).json({ success: false, message: 'Unauthorized.' });
      return;
    }

    const client = getSupabaseClient(req.token);
    const { data, error } = await client
      .from('users')
      .select('id, email, username, name, phone, avatar_url, prize, introduce, role, active')
      .eq('id', userId)
      .maybeSingle();

    if (error) throw error;
    if (!data) {
      res.status(404).json({ success: false, message: 'User profile not found.' });
      return;
    }

    res.json({
      success: true,
      data,
    });
  } catch (err: any) {
    res.status(500).json({
      success: false,
      message: err.message || 'Failed to load profile.',
    });
  }
});

// PATCH /api/v1/users/me
router.patch('/me', requireAuth, async (req: AuthenticatedRequest, res: Response) => {
  try {
    const userId = req.user?.id;
    if (!userId) {
      res.status(401).json({ success: false, message: 'Unauthorized.' });
      return;
    }

    const { name, phone, prize, introduce, avatar_url } = req.body ?? {};
    const updatePayload: Record<string, string | null> = {};

    if (name !== undefined) {
      if (typeof name !== 'string' || name.trim().length === 0) {
        res.status(400).json({
          success: false,
          message: 'Display name cannot be empty.',
        });
        return;
      }
      updatePayload.name = name.trim();
    }

    if (phone !== undefined) {
      updatePayload.phone = typeof phone === 'string' ? phone.trim() : null;
    }
    if (prize !== undefined) {
      updatePayload.prize = typeof prize === 'string' ? prize.trim() : null;
    }
    if (introduce !== undefined) {
      updatePayload.introduce = typeof introduce === 'string' ? introduce.trim() : null;
    }
    if (avatar_url !== undefined) {
      updatePayload.avatar_url = typeof avatar_url === 'string' ? avatar_url.trim() : null;
    }

    if (Object.keys(updatePayload).length === 0) {
      res.status(400).json({
        success: false,
        message: 'No valid profile fields provided to update.',
      });
      return;
    }

    const client = getSupabaseClient(req.token);
    const { data, error } = await client
      .from('users')
      .update(updatePayload)
      .eq('id', userId)
      .select('id, email, username, name, phone, avatar_url, prize, introduce, role, active')
      .single();

    if (error) throw error;

    res.json({
      success: true,
      data,
      message: 'Profile updated successfully.',
    });
  } catch (err: any) {
    res.status(500).json({
      success: false,
      message: err.message || 'Failed to update profile.',
    });
  }
});

// POST /api/v1/users/me/avatar
router.post('/me/avatar', requireAuth, (req: AuthenticatedRequest, res: Response) => {
  avatarUpload.single('avatar')(req, res, async (uploadErr: any) => {
    if (uploadErr) {
      if (uploadErr instanceof multer.MulterError && uploadErr.code === 'LIMIT_FILE_SIZE') {
        res.status(413).json({
          success: false,
          message: 'Avatar file size exceeds the 5 MB limit.',
        });
        return;
      }
      if (uploadErr.message === 'INVALID_MIME_TYPE') {
        res.status(400).json({
          success: false,
          message: 'Unsupported image type. Allowed formats: JPEG, PNG, WebP.',
        });
        return;
      }
      res.status(400).json({
        success: false,
        message: uploadErr.message || 'Invalid avatar upload payload.',
      });
      return;
    }

    try {
      const userId = req.user?.id;
      if (!userId) {
        res.status(401).json({ success: false, message: 'Unauthorized.' });
        return;
      }

      const file = req.file;
      if (!file) {
        res.status(400).json({
          success: false,
          message: 'Avatar image file is required (multipart field "avatar").',
        });
        return;
      }

      const ext = ALLOWED_MIME_TO_EXT[file.mimetype] || 'jpg';
      const filePath = `avatars/${userId}/avatar_${Date.now()}.${ext}`;
      const client = getSupabaseClient(req.token);

      const { error: storageErr } = await client.storage
        .from(IMAGE_BUCKET)
        .upload(filePath, file.buffer, {
          contentType: file.mimetype,
          upsert: true,
        });

      if (storageErr) {
        res.status(500).json({
          success: false,
          message: `Failed to upload avatar to storage bucket "${IMAGE_BUCKET}": ${storageErr.message}`,
        });
        return;
      }

      const {
        data: { publicUrl },
      } = client.storage.from(IMAGE_BUCKET).getPublicUrl(filePath);

      const { error: updateErr } = await client
        .from('users')
        .update({ avatar_url: publicUrl })
        .eq('id', userId)
        .select('id, avatar_url')
        .single();

      if (updateErr) throw updateErr;

      res.json({
        success: true,
        data: {
          avatar_url: publicUrl,
        },
        message: 'Avatar uploaded successfully.',
      });
    } catch (err: any) {
      res.status(500).json({
        success: false,
        message: err.message || 'Failed to upload avatar.',
      });
    }
  });
});

// GET /api/v1/users/me/joined-sessions
router.get(
  '/me/joined-sessions',
  requireAuth,
  async (req: AuthenticatedRequest, res: Response) => {
    try {
      const userId = req.user?.id;
      if (!userId) {
        res.status(401).json({ success: false, message: 'Unauthorized.' });
        return;
      }

      const { page, limit, from, to } = parsePaginationParams(
        req.query as Record<string, unknown>
      );
      const client = getSupabaseClient(req.token);

      const { data, count, error } = await client
        .from('users_sessions_joined')
        .select('created_at, session:sessions!inner(*)', { count: 'exact' })
        .eq('user_id', userId)
        .order('created_at', { ascending: false })
        .order('session_id', { ascending: false })
        .range(from, to);

      if (error) throw error;

      const sessions = (data || []).map((row: any) => row.session).filter(Boolean);

      res.json({
        success: true,
        data: sessions,
        pagination: buildPaginationMeta(page, limit, count ?? 0),
      });
    } catch (err: any) {
      res.status(500).json({
        success: false,
        message: err.message || 'Failed to load joined sessions.',
      });
    }
  }
);

// GET /api/v1/users/me/favourite-sessions
router.get(
  '/me/favourite-sessions',
  requireAuth,
  async (req: AuthenticatedRequest, res: Response) => {
    try {
      const userId = req.user?.id;
      if (!userId) {
        res.status(401).json({ success: false, message: 'Unauthorized.' });
        return;
      }

      const { page, limit, from, to } = parsePaginationParams(
        req.query as Record<string, unknown>
      );
      const client = getSupabaseClient(req.token);

      const { data, count, error } = await client
        .from('users_sessions_favourite')
        .select('session_id, session:sessions!inner(*)', { count: 'exact' })
        .eq('user_id', userId)
        .neq('is_favourite', false)
        .order('session_id', { ascending: false })
        .range(from, to);

      if (error) throw error;

      const sessions = (data || []).map((row: any) => row.session).filter(Boolean);

      res.json({
        success: true,
        data: sessions,
        pagination: buildPaginationMeta(page, limit, count ?? 0),
      });
    } catch (err: any) {
      res.status(500).json({
        success: false,
        message: err.message || 'Failed to load favourite sessions.',
      });
    }
  }
);

export default router;
