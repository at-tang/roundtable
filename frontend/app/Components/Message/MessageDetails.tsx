import { MessageDto } from "@/app/api/types";
import Image from "next/image";
import AnnouncementRoundedIcon from '@mui/icons-material/AnnouncementRounded';

export default function MessageDetails({message}: {message: MessageDto}) {
    return (
        <div className="flex min-w-0">
            <div className="flex w-15 shrink-0 flex-col items-start justify-start">
                <Image src={message.profilePicture} alt="Profile Picture" width={512} height={512} className="w-12 h-12 shrink-0 rounded-full border-2 border-outline object-cover"/>

            </div>

            <div className="ml-3 flex min-w-0 flex-1 flex-col items-start">
                
                <p className="max-w-full break-words [overflow-wrap:anywhere] text-lg"><b>{message.username}</b> on {new Date(message.dateCreated).toLocaleDateString()} - {new Date(message.dateCreated).toLocaleTimeString()}</p>
                {message.pinned && <AnnouncementRoundedIcon className="text-yellow-300"/>}
                <div dangerouslySetInnerHTML={{__html: message.content}} className="message-content w-full min-w-0"/>
            </div>

            
            
        </div>
    )

}