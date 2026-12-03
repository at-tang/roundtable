"use client"
import { getChannelDetails } from "@/app/api/channel";
import type { ChannelDetailDto, MessageDto } from "@/app/api/types";
import LoadingScreen from "@/app/Components/Loading/LoadingScreen";
import { useSession } from "next-auth/react";
import { useParams, useRouter } from "next/navigation";
import { Suspense, useEffect, useState } from "react";

export default function MainChannelView() {
    return (
        <Suspense>
            <MainChannel/>
        </Suspense>
    )
}

function MainChannel() {
    const {data: session, status} = useSession();
    const params = useParams<{id: string}>();
    const router = useRouter();

    const [channel, setChannel] = useState<ChannelDetailDto>();
    const [messages, setMessages] = useState<MessageDto[]>([]);
    const [pinnedMessages, setPinnedMessages] = useState<MessageDto[]>([]);


    useEffect(() => {
        if (status === 'loading') return
        setupChannelContent();
        
    }, [session, status])

    const setupChannelContent = async () => {
        const channelDetails: ChannelDetailDto | undefined = await getChannelDetails(Number(params.id), session?.id_token);
        setChannel(channelDetails);

    }

    return (
        <div>
            {channel?.groupId}

            

        </div>
    )

}