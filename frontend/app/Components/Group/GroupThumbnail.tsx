import { GroupThumbnailDto } from "@/app/api/types";
import Image from "next/image";

export default function GroupThumbnail({group}: {group: GroupThumbnailDto}) {
    return (
        <main className="rounded-lg border border-outline p-3 text-text-dark w-64 h-64">
            <Image src={group.profilePicture} alt={`${group.name} Profile Picture`} width={16}  className="rounded-full border-2 border-light-text"/>
            <h1 className="text-lg mb-2">{group.name}</h1>
            <hr className="mb-4"/>

        </main>
    )
}