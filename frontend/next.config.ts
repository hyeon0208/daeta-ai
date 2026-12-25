import type { NextConfig } from 'next'

const nextConfig: NextConfig = {
  cacheComponents: true,
  partialPrefetching: true,
  // The address of a branch is the way into it.
  headers: async () => [{ source: '/:path*', headers: [{ key: 'Referrer-Policy', value: 'no-referrer' }] }],
  // The development server would print invite codes and what people wrote.
  logging: { incomingRequests: false, serverFunctions: false },
  // A parent folder also has a package-lock.json (pmaster root, or the project root after copying).
  turbopack: { root: import.meta.dirname },
}

export default nextConfig
