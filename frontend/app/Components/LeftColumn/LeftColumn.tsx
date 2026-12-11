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
        <button onClick={() => {clickFunction()}}  className="hover:cursor-pointer text-accent-medium hover:bg-accent-medium hover:text-white hover:scale-102 transition-all flex gap-6 items-center text-2xl w-full overflow-hidden justify-start rounded-lg py-1">
            <div className="md:text-5xl text-[40px] flex w-12 shrink-0 items-center justify-center md:w-15">{children}</div>
            <div className={(((expand === true ? "visible " : "hidden"))) + (" min-w-0 flex-1 truncate whitespace-nowrap flex justify-start w-full")}>{text}</div>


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

                    <button onClick={() => {setExpand((prev) => {return !prev})}} className=" self-start w-full flex items-center hover:cursor-pointer">
                        <Image src="/roundtable_logo_fill_accent.png" alt="Logo" width={512} height={512} className={"max-w-12 md:max-w-15 transition-all" + (((expand ? " -rotate-90 " : " rotate-0 ")))}/>
                        <p className={"ml-5 text-4xl" + (((expand ? " visible" : " invisible ")))}>Roundtable</p>

                    </button>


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
                    link="/u/settings/user"
                    expand={expand}
                    clickFunction={() => {router.push("/u/settings/user")}}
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