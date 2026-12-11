import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  /* config options here */
  experimental: {
    agentFeedback: true,
  },
  cacheComponents: true,
  partialPrefetching: true,
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },
  images: {
  remotePatterns: [
    {
      protocol: "https",
      hostname: "roundtable-bucket.s3.us-east-2.amazonaws.com",
      pathname: "/**",
    },
  ],
  }
};

export default nextConfig;
