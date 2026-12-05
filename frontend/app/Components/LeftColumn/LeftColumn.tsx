import { ReactNode, useState } from "react";
import HomeRoundedIcon from '@mui/icons-material/HomeRounded';
import ManageSearchRoundedIcon from '@mui/icons-material/ManageSearchRounded';
import GroupAddRoundedIcon from '@mui/icons-material/GroupAddRounded';
import LogoutRoundedIcon from '@mui/icons-material/LogoutRounded';
import SettingsRoundedIcon from '@mui/icons-material/SettingsRounded';
import CalendarMonthRoundedIcon from '@mui/icons-material/CalendarMonthRounded';
import BookmarkRoundedIcon from '@mui/icons-material/BookmarkRounded';
import { useRouter } from "next/navigation";
import { signOut } from "next-auth/react";
import Image from "next/image";
function LeftColumnButton({text="", link="/u/home", clickFunction=() => {}, expand, children}: {text: string, link: string, clickFunction?: () => any, expand: boolean, children: ReactNode}) {
    const router = useRouter();
    return (
        <button onClick={() => {clickFunction()}}  className={`hover:cursor-pointer text-accent-medium hover:scale-102 transition-all flex gap-6 items-center text-3xl w-full overflow-hidden justify-start ${expand ? "" : "md:pl-1.5"}`}>
            <div className="text-5xl shrink-0 ">{children}</div>
            <div className={(((expand === true ? "visible " : "hidden"))) + (" min-w-0 flex-1 truncate whitespace-nowrap flex justify-start")}>{text}</div>


        </button>
    )
}
export default function LeftColumn() {
    const [expand, setExpand] = useState(false);
    const router = useRouter();
    return (
        <>
            <div className = "bg-white h-full w-24 md:w-27 shadow-lg/30 transition-all">
                

            </div>

            <div className={"bg-white h-full transition-all  inset-0 absolute z-50 flex flex-col shadow-xl/50 " + (((expand === true ? " w-108 " : " w-24 md:w-27 ")))}>

                <div className="flex flex-col gap-6 items-center w-full p-6 flex-1">
                    <LeftColumnButton
                    text=""
                    link="expand"
                    expand={expand}
                    clickFunction={() => {setExpand((prev) => {return !prev})}}
                    >
                        <Image src="/roundtable_logo_fill_accent.png" alt="Logo" width={512} height={512} className={"w-12 transition-all" + (((expand ? " -rotate-90 " : " rotate-0 ")))}/>
                        
                    </LeftColumnButton>

                    <div/>


                    <LeftColumnButton
                    text="Home"
                    link="/u/home"
                    expand={expand}
                    clickFunction={() => {router.push("/u/home")}}
                    >
                        <HomeRoundedIcon fontSize="inherit"/>
                        
                    </LeftColumnButton>

                    <LeftColumnButton
                    text="Create New Group"
                    link="/u/group/create"
                    clickFunction={() => {router.push("/u/group/create")}}
                    expand={expand}
                    >
                        <GroupAddRoundedIcon fontSize="inherit"/>
                        
                    </LeftColumnButton>

                    <LeftColumnButton
                    text="Explore Groups"
                    link="/u/group/create"
                    expand={expand}
                    clickFunction={() => {router.push("/u/group/create")}}
                    >
                        <ManageSearchRoundedIcon fontSize="inherit"/>
                        
                    </LeftColumnButton>

  

                    <LeftColumnButton
                    text="Bookmarks"
                    link="/u/group/create"
                    expand={expand}
                    clickFunction={() => {router.push("/u/group/create")}}
                    >
                        <BookmarkRoundedIcon fontSize="inherit"/>
                        
                    </LeftColumnButton>                    

                    <LeftColumnButton
                    text="My Events"
                    link="/u/group/create"
                    expand={expand}
                    clickFunction={() => {router.push("/u/group/create")}}
                    >
                        <CalendarMonthRoundedIcon fontSize="inherit"/>
                        
                    </LeftColumnButton>
                    <div className="flex-1"/>

                    <LeftColumnButton
                    text="Settings"
                    link="/u/group/create"
                    expand={expand}
                    clickFunction={() => {router.push("/u/group/create")}}
                    >
                        <SettingsRoundedIcon fontSize="inherit"/>
                        
                    </LeftColumnButton>
                    <LeftColumnButton
                    text="Sign Out"
                    link="signout"
                    expand={expand}
                    clickFunction={() => {signOut({callbackUrl: "/login"})}}
                    >
                        <LogoutRoundedIcon fontSize="inherit"/>
                        
                    </LeftColumnButton>

                </div>



            </div>
        </>
    )
}