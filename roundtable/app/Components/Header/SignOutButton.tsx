import { signOut } from "next-auth/react";
import DefaultButton from "../Button/DefaultButton";

export default function SignOutButton() {
    return (
        <DefaultButton
        text="Sign Out"
        click={() => signOut({callbackUrl: "/login"})}
        />

    )
}