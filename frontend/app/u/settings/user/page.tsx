"use client"

import { uploadFileToS3 } from "@/app/api/s3";
import { PresignUploadRequest, PresignUploadResponse } from "@/app/api/types";
import { changeProfilePicture, changeUsername } from "@/app/api/user";
import DefaultButton from "@/app/Components/Button/DefaultButton";
import FileUpload from "@/app/Components/Search/FileUpload";
import SingleLineInput from "@/app/Components/Search/SingleLineInput";
import Heading from "@/app/Components/Text/Heading";
import { useSession } from "next-auth/react";
import { useEffect, useState } from "react";

export default function UserSettingsPage() {

    const {data: session, status} = useSession();

    const [newUsername, setNewUsername] = useState("");
    const [newProfilePicture, setNewProfilePicture] = useState<File>();

    const [canSubmit, setCanSubmit] = useState(false);

    const handleChangeUsername = async () => {
        setCanSubmit(false)
        const response = await changeUsername(newUsername, session?.id_token);
        setCanSubmit(true)
    }

    const handleChangeProfilePicture = async () => {
        if (!newProfilePicture) return
        setCanSubmit(false)
        const request: PresignUploadRequest = {
            contentType: newProfilePicture?.type,
            fileSize: newProfilePicture?.size
        }
        const response: PresignUploadResponse = await changeProfilePicture(request, session?.id_token);
        const submitToS3 = await uploadFileToS3(newProfilePicture, response.link, response.key);

        setCanSubmit(true)
    }

    useEffect(() => {
        if (status === "loading") return
        setCanSubmit(true);
    }, [status, session])

    return (
        <div>
            <Heading text="Settings"/>

            <SingleLineInput promptText={"Change Username"} value={newUsername} onChange={(e) => {setNewUsername(e)}}
             placeholder={""} minLength={0} maxLength={20}  />   

            <DefaultButton clickFunction={() => {handleChangeUsername()}}>
                Submit
            </DefaultButton> 

            <div className="mb-3"/>  

            <div className="h-px bg-outline"/>

            <FileUpload onChange={(nextValue) => {setNewProfilePicture(nextValue)}} accepts="images/*"/>
            <DefaultButton clickFunction={() => {handleChangeProfilePicture()}}>
                Submit
            </DefaultButton>
        </div>
    )
}