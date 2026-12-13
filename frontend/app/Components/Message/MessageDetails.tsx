import { MessageDto } from "@/app/api/types";
import Image from "next/image";
import AnnouncementRoundedIcon from '@mui/icons-material/AnnouncementRounded';

export default function MessageDetails({message}: {message: MessageDto}) {
    return (
        <div>

            <div className="flex gap-3 items-center">
                <Image src={message.profilePicture} alt="Profile Picture" width={512} height={512} className="w-8 h-8 rounded-full border-2 border-outline object-cover"/>
                <p className="font"><b>{message.username}</b> on {new Date(message.dateCreated).toLocaleDateString()} - {new Date(message.dateCreated).toLocaleTimeString()}</p>
                {message.pinned && <AnnouncementRoundedIcon className="text-yellow-300"/>}
            </div>

            <div dangerouslySetInnerHTML={{__html: message.content}} className="ml-12"/>
            
        </div>
    )

}