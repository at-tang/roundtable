"use client";

import Image from "next/image";
import DefaultButton from "../Components/Button/DefaultButton";
import { signIn } from "next-auth/react";

export default function LoginPage() {

    return (
        <>
            <div className="h-dvh w-dvw bg-[url('/placeholder_background.png')] bg-cover flex items-center justify-center text-text-light">
                <div className="p-6 w-lg bg-white rounded-lg flex flex-col justify-center">
                    
                    
                    <h1 className="text-center text-5xl font-bold text-text-dark mb-3">Login / Sign Up</h1>
                    <div className="bg-text-light h-0.5 w-full mb-6"/>
                    <div className="flex flex-col gap-3">
                        <DefaultButton text="Sign In with Google" clickFunction={() => {signIn("google", {callbackUrl: "/u/home"})}}/>
                        <DefaultButton text="Sign In with GitHub" clickFunction={() => {signIn("github")}}/>

                    </div>
                    

     


                    

                    <div className="mb-6"/>

                    <div className="flex items-center justify-center">
                        <Image src="/roundtable_logo_fill_accent.png" alt="Roundtable" width={512} height={512} className="w-32"/>

                    </div>

                    
             

                </div>


            </div>
        </>
    )

}