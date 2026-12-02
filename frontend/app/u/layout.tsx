"use client"
import { useSession } from "next-auth/react"
import { useRouter } from "next/navigation"
import { useEffect } from "react"
import Header from "../Components/Header/header";
import LeftColumn from "../Components/LeftColumn/LeftColumn";

export default function ULayout({children}: LayoutProps<"/">) {

    const { status, data: session } = useSession()
    const router = useRouter();

    useEffect(() => {
        // Redirect user if not authenticated
        if (status === "loading") return
        if (!session) router.replace("/login");
    }, [status, session?.id_token])

    return (
        <div className="font-questrial flex h-dvh w-full flex-col overflow-hidden text-text-light">
            <Header/>
            <main className="flex min-h-0 w-full flex-1">
                <LeftColumn/>

                <div className="min-h-0 min-w-0 flex-1 bg-[url('/placeholder_background.svg')] p-6 lg:p-12 bg-cover">
                    <div className="h-full w-full overflow-auto rounded-lg bg-white p-6 shadow-lg/30 scrollbar-thumb-accent-light">
                        {children}
                    </div>
                </div>
            </main>
        </div>
    )
}