"use client"

import { getGroupDetails } from "@/app/api/group";
import { GroupDetailDto } from "@/app/api/types";
import DefaultButton from "@/app/Components/Button/DefaultButton";
import LoadingScreen from "@/app/Components/Loading/LoadingScreen";
import Heading from "@/app/Components/Text/Heading";
import FolderDetail from "@/app/Components/Folder/FolderDetail";
import { useSession } from "next-auth/react";
import Image from "next/image";
import { useParams } from "next/navigation"
import { Suspense, useEffect, useState } from "react";
import CreateChannelButton from "./CreateChannel";
import ChannelThumbnail from "@/app/Components/Channel/ChannelThumbnail";
import CreateFolder from "./CreateFolder";



export default function GroupHomepage() {
    return (
        <Suspense>
            <GroupHomepageView/>
        </Suspense>
    )

}
function GroupHomepageView() {

    const params = useParams<{id: string}>();
    const {data: session, status} = useSession();
    const [loading, setLoading] = useState(true)

    const [group, setGroup] = useState<GroupDetailDto>();

    const retrieveGroup = async () => {
        const idLong: number = Number(params.id);
        const response = await getGroupDetails(idLong, session?.id_token);
        setGroup(response)
        setLoading(false)
    }

    useEffect(() => {
        if (status == "loading") return
        if (!Number.isFinite(Number(params.id))) {
            return 
        }
        retrieveGroup();

    }, [status])

    useEffect(() => {console.log(group)}, [group])



    

    return (
        <>
            {loading &&
                <LoadingScreen/>
            }



            <div className="h-48 md:h-72 w-full bg-cover rounded-lg flex flex-col p-3 mb-6" style={{ backgroundImage: `url("${group?.banner}")` }}>
                <div className="flex">
                    <div className="flex-1"/>
                    <DefaultButton text="Change Banner" clickFunction={() => {}}/>
                </div>
                <div className="flex-1"/>
                <div className="flex items-center gap-3">
                    <Image src={group?.profilePicture ?? "/profile_picture_placeholder.png"} alt="Group Profile Picture" width={512} height={512} className="w-12 rounded-full border-3 border-text-light"/>
                     <h1 className="text-3xl text-white font-bold text-shadow-md/20">{group?.name}</h1>

                </div>

            </div>

            <section className="border-1 border-outline rounded-lg p-6 mb-6">
                <p className="text-text-light mb-3">DESCRIPTION</p>
                 <div className="editor-classes" dangerouslySetInnerHTML={{__html: group?.description} }/>

            </section>

           

            <section className="mb-6">
                <Heading text="Channels"/>
                <div className="p-3 flex gap-3 flex-col">
                {
                    group?.channels.map((channel) => {return (
                        <div key={channel.id}>
                            <ChannelThumbnail channel={channel}/>

                        </div>
                    )})
                }
                </div>
                {group && <CreateChannelButton groupId={group.id}/>}
            </section>

            <section>

                <Heading text="Resources"/>
                <div className="mt-3 flex flex-col gap-3 mb-3">
                    {group?.folders.map((folder) => (
                        <FolderDetail key={folder.id} folder={folder}/>
                    ))}
                </div>
                {group && <CreateFolder groupId={group.id}/>}
            </section>

            
            
        </>
    )
}