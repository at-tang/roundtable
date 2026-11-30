import Image from "next/image";
import SignOutButton from "./SignOutButton";

export default function Header() {
    return(
        <header className="h-32 w-full bg-container">
            <div className="px-6 py-3 flex items-center justify-center">
                <Image src="/roundtable_watermark_light.png" alt="Roundtable Logo" width={12}/>
                <div className="flex-1"/>
                <SignOutButton/>
            </div>
        </header>
    )
}