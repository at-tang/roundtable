import Image from "next/image";
import SignOutButton from "./SignOutButton";

export default function Header() {
    return(
        <header className="h-20 w-full bg-container flex items-center justify-center">
            <div className="px-6 py-3 flex items-center justify-center w-full">
                <Image src="/roundtable_watermark_light.png" alt="Roundtable Logo" width={512} height={512} className="w-56 select-none"/>
                <div className="flex-1"/>
                <SignOutButton/>
            </div>
        </header>
    )
}