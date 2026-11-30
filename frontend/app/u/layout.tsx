"use client"
import { useSession } from "next-auth/react"
import { useRouter } from "next/navigation"
import { useEffect } from "react"
import Header from "../Components/Header/header";

export default function ULayout({children}: LayoutProps<"/">) {

    const { status, data: session } = useSession()
    const router = useRouter();

    useEffect(() => {
        // Redirect user if not authenticated
        if (status === "loading") return
        if (!session) router.replace("/login");
    }, [status, session?.id_token])

    return (
        <>
            <body className="font-questrial">
                <Header/>
                <main className="flex w-dvw h-max">
                    
                    <div className="flex-1">
                        {children}
                    </div>
                     
                </main>
                
            </body>
        </>
    )
}