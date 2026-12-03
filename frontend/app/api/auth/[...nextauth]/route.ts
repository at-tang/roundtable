import NextAuth from "next-auth"
import GoogleProvider from "next-auth/providers/google"

async function refreshAccessToken(token: Record<string, unknown>) {
    const response = await fetch('https://oauth2.googleapis.com/token', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        body: new URLSearchParams({
            client_id: process.env.GOOGLE_CLIENT_ID!,
            client_secret: process.env.GOOGLE_CLIENT_SECRET!,
            grant_type: 'refresh_token',
            refresh_token: token.refreshToken as string,
        }),
    });

    const refreshedTokens = await response.json();

    if (!response.ok) {
        throw refreshedTokens;
    }

    return {
        ...token,
        accessToken: refreshedTokens.access_token,
        expiresAt: Math.floor(Date.now() / 1000) + refreshedTokens.expires_in,
        refreshToken: refreshedTokens.refresh_token ?? token.refreshToken,
        idToken: refreshedTokens.id_token ?? token.idToken,
    };
}
const {handlers} = NextAuth({
  providers: [
    GoogleProvider({
      clientId: process.env.GOOGLE_CLIENT_ID!,
      clientSecret: process.env.GOOGLE_CLIENT_SECRET!,
      authorization: {
          params: {
                access_type: 'offline',
                prompt: 'consent',
                response_type: 'code',

          },
      },
    }),

  ],
  callbacks: {
    
    // Register the verified Google identity before allowing the sign-in.
    async signIn({ account }) {
      if (!account?.id_token) {
        console.error("Google sign-in did not provide an ID token");
        return false;
      }

      const backendUrl = process.env.NEXT_PUBLIC_BACKEND;
      if (!backendUrl) {
        console.error("BACKEND is not configured; cannot sync user");
        return false;
      }

      try {
        const response = await fetch(`${backendUrl}/api/private/auth/sync-user`, {
          method: "POST",
          headers: { Authorization: `Bearer ${account.id_token}` },
        });

        if (!response.ok) {
          console.error(`Backend user sync failed (${response.status})`);
          return false;
        }

        return true;
      } catch (error) {
        console.error("Failed to sync user with Spring Boot", error);
        return false;
      }
    },
    /*
      async jwt({ token, account }) {
      // 1. Save id_token to the JWT on initial sign-in
      if (account) {
        token.id_token = account.id_token;
        token.accessToken = account.access_token;
        token.refreshToken = account.refresh_token;
      }
      return token;
    },
    */
            async jwt({ token, user, account }) {
            if (user) {
                token.id = user.id;
            }

            if (account) {
                token.accessToken = account.access_token;
                token.expiresAt = account.expires_at;
                token.refreshToken = account.refresh_token;
                token.idToken = account.id_token;
            }

            if (token.expiresAt && Date.now() < (token.expiresAt as number) * 1000) {
                return token;
            }

            if (token.refreshToken) {
                try {
                    return await refreshAccessToken(token);
                } catch {
                    return {...token, error: 'RefreshTokenError'};
                }
            }

            return token;
        },
    async session({ session, token }) {
      // 2. Pass id_token to the client session
      session.id_token = token.idToken;
      session.accessToken = token.accessToken;
      return session;
    },
  },
})

export const {GET, POST} = handlers