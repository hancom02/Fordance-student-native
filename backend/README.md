# FOR DANCE Backend REST API

Express + TypeScript REST API connecting the FOR DANCE Android app to Supabase PostgreSQL & Storage.

## Environment Variables

- `PORT` (default `3000`)
- `SUPABASE_URL`
- `SUPABASE_ANON_KEY`
- `SUPABASE_IMAGE_BUCKET` (default `images`)

## Supabase Storage (`images` bucket) & Profile RLS Setup

Student avatar uploads (`POST /api/v1/users/me/avatar`) store images inside the public `images` bucket under `avatars/<userId>/avatar_<timestamp>.<ext>`. Run the following SQL in Supabase SQL Editor:

```sql
CREATE POLICY "Public read images"
ON storage.objects
FOR SELECT
TO public
USING (bucket_id = 'images');

CREATE POLICY "Users can upload own avatar"
ON storage.objects
FOR INSERT
TO authenticated
WITH CHECK (
  bucket_id = 'images'
  AND (storage.foldername(name))[1] = 'avatars'
  AND (storage.foldername(name))[2] = auth.uid()::text
);

CREATE POLICY "Users can update own avatar"
ON storage.objects
FOR UPDATE
TO authenticated
USING (
  bucket_id = 'images'
  AND (storage.foldername(name))[1] = 'avatars'
  AND (storage.foldername(name))[2] = auth.uid()::text
);

CREATE POLICY "Users can delete own avatar"
ON storage.objects
FOR DELETE
TO authenticated
USING (
  bucket_id = 'images'
  AND (storage.foldername(name))[1] = 'avatars'
  AND (storage.foldername(name))[2] = auth.uid()::text
);

CREATE POLICY "Users can update own profile"
ON public.users
FOR UPDATE
TO authenticated
USING (auth.uid() = id)
WITH CHECK (auth.uid() = id);
```

## Scripts

```bash
npm run dev            # Start development server with hot reload
npm run build          # Compile TypeScript to dist/
npm run test:endpoints # Run endpoint & pagination verification script
```
