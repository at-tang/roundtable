import Image from "next/image";
import SignOutButton from "./SignOutButton";

import HomeRoundedIcon from '@mui/icons-material/HomeRounded';import Link from "next/link";
import SearchRoundedIcon from '@mui/icons-material/SearchRounded';
import NotificationsActiveRoundedIcon from '@mui/icons-material/NotificationsActiveRounded';
import CollectionsBookmarkRoundedIcon from '@mui/icons-material/CollectionsBookmarkRounded';
import GroupAddRoundedIcon from '@mui/icons-material/GroupAddRounded';
export default function Header() {
    return(
        <header className="h-20 w-full bg-container flex items-center justify-center">
            <div className="px-6 py-3 flex items-center justify-center w-full gap-6">
                <Image src="/roundtable_watermark_light.png" alt="Roundtable Logo" width={512} height={512} className="w-60 select-none"/>
                <div className="flex-1"/>
                <Link href="/u/home">
                    <HomeRoundedIcon fontSize="large" className="hover:scale-105 transition-all"/>
                </Link>

                <Link href="/u/group/create">
                    <GroupAddRoundedIcon fontSize="large" className="hover:scale-105 transition-all"/>
                </Link>

                <Link href="/u/explore">
                    <SearchRoundedIcon fontSize="large" className="hover:scale-105 transition-all"/>
                </Link>

                <Link href="/u/home">
                    <CollectionsBookmarkRoundedIcon fontSize="large" className="hover:scale-105 transition-all"/>
                </Link>

                <SignOutButton/>
            </div>
        </header>
    )
}