"use client"

import { GroupThumbnailDto } from "@/app/api/types";
import Image from "next/image";
import DefaultButton from "../Button/DefaultButton";
import { useRouter } from "next/navigation";
import { addUserToGroup, removeUserFromGroupSelf } from "@/app/api/group";
import { useSession } from "next-auth/react";
import { useState } from "react";

export default function GroupThumbnail({group}: {group: GroupThumbnailDto}) {
    const router = useRouter();
    const {data: session, status} = useSession();
    const [inGroup, setInGroup] = useState(group.userJoined);

    const handleUserJoinGroup = async () => {
        if (!inGroup) {
            const response = await addUserToGroup(group.id, session?.id_token);
        }
        else {
            const response = await removeUserFromGroupSelf(group.id, session?.id_token);
        }
        //router.push(`/u/group/${group.id}/home`)
        setInGroup((old) => {return !old});
    }
    return (
        <main className="rounded-lg border border-outline text-text-dark w-64 h-64 relative">
            <div className="w-full h-24 bg-cover rounded-t-lg" style={{ backgroundImage: `url("${group.banner}")` }}>

            </div>

            <div className="absolute inset-0 p-3 flex flex-col">
                <div className="mb-15"></div>

                <Image src={group.profilePicture} alt={`${group.name} Profile Picture`} width={512} height={512}  className="rounded-full border-3 border-text-light w-12 mb-1.5"/>
                <h1 className="text-lg mb-2 text-text-light">{group.name}</h1>
                <hr className="mb-4"/>


                <div className="flex justify-center flex-1 items-center gap-6">
                    <DefaultButton text="Enter" clickFunction={() => {router.push(`/u/group/${group.id}/home`)}}/>

                    <DefaultButton clickFunction={() => {handleUserJoinGroup()}}>
                        {(inGroup === true) ? "Leave" : "Join"}
                    </DefaultButton>

                </div>

                
            </div>



        </main>
    )
}