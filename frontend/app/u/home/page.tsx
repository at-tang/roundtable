"use client"

import { getUserGroups } from "@/app/api/group";
import { GroupThumbnailDto } from "@/app/api/types";
import GroupThumbnail from "@/app/Components/Group/GroupThumbnail";
import Heading from "@/app/Components/Text/Heading";
import { useSession } from "next-auth/react"
import { useEffect, useState } from "react";

export default function HomePage() {

    const {data: session, status} = useSession();

    const [groups, setGroups] = useState<GroupThumbnailDto[]>([]);

    useEffect(() => {
        if (status == "loading") return
        retrieveUserGroups();
        
    }, [status])

    useEffect(() => {console.log(session)}, [session, status])

    const retrieveUserGroups = async () => {
        const response: GroupThumbnailDto[] = await getUserGroups(session?.id_token);
        setGroups(response);
    }

    return (
        <div className="flex flex-col">
            <Heading text={`Welcome, ${session?.user?.name}`}/>
            <div className="flex-1 grid grid-cols-[repeat(auto-fit,256px)] mt-3 gap-3 place-items-center place-content-center">
                {
                    groups.map((group) => {
                        return <GroupThumbnail key={group.id} group={group}/>
                    })
                }
            </div>
        </div>
    )
}