import express, { Request, Response, NextFunction } from 'express';
import cors from 'cors';
import dotenv from 'dotenv';

import authRoutes from './routes/auth';
import discoverRoutes from './routes/discover';
import catalogRoutes from './routes/catalog';
import sessionRoutes from './routes/sessions';
import classRoutes from './routes/classes';
import instructorRoutes from './routes/instructors';
import userRoutes from './routes/users';

dotenv.config();

const app = express();
const port = process.env.PORT || 3000;

// Middlewares
app.use(cors());
app.use(express.json());

// Routes
app.use('/api/v1/auth', authRoutes);
app.use('/api/v1/discover', discoverRoutes);
app.use('/api/v1/catalog', catalogRoutes);
app.use('/api/v1/sessions', sessionRoutes);
app.use('/api/v1/classes', classRoutes);
app.use('/api/v1/instructors', instructorRoutes);
app.use('/api/v1/users', userRoutes);

// Root welcome route
app.get('/', (_req: Request, res: Response) => {
  res.json({
    service: 'fordance-backend',
    status: 'running',
    version: '1.1.0',
    endpoints: {
      health: '/health',
      auth: '/api/v1/auth/login',
      discover: '/api/v1/discover/feeds',
      catalogSessions: '/api/v1/catalog/sessions?page=1&limit=10',
      catalogClasses: '/api/v1/catalog/classes?page=1&limit=10',
      catalogInstructors: '/api/v1/catalog/instructors?page=1&limit=10',
      sessionDetail: '/api/v1/sessions/:id',
      classDetail: '/api/v1/classes/:id',
      instructorDetail: '/api/v1/instructors/:id',
      instructorSessions: '/api/v1/instructors/:id/sessions?page=1&limit=10',
      instructorClasses: '/api/v1/instructors/:id/classes?page=1&limit=10',
      userProfile: '/api/v1/users/me',
      userAvatar: '/api/v1/users/me/avatar',
      userJoinedSessions: '/api/v1/users/me/joined-sessions?page=1&limit=10',
      userFavouriteSessions: '/api/v1/users/me/favourite-sessions?page=1&limit=10',
    },
  });
});

// Health check
app.get('/health', (_req: Request, res: Response) => {
  res.json({
    status: 'ok',
    service: 'fordance-backend',
    version: '1.1.0',
    timestamp: new Date().toISOString(),
  });
});

// Central Error Handler
app.use((err: any, _req: Request, res: Response, _next: NextFunction) => {
  console.error('Unhandled server error:', err);
  res.status(500).json({
    success: false,
    message: err.message || 'Internal server error',
  });
});

if (process.env.NODE_ENV !== 'test') {
  app.listen(Number(port), '0.0.0.0', () => {
    console.log(`[FOR DANCE Backend] Server running at http://0.0.0.0:${port}`);
    console.log(`[FOR DANCE Backend] Health check: http://localhost:${port}/health`);
  });
}

export default app;
