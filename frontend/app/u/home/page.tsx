"use client"

import { useSession } from "next-auth/react"

export default function HomePage() {

    const {data: session, status} = useSession();
    return (
        <>
            <h1 className="text-3xl mb-3 lg:text-5xl">Welcome, {session?.user?.name}</h1>
            <div className="h-[0.5] bg-text-light"/>
        </>
    )
}