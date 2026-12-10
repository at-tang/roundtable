import { useEffect, useState } from "react";
import FileUpload from "../Search/FileUpload";
import { CreateNewResourceDto } from "@/app/api/types";
import DefaultButton from "../Button/DefaultButton";
import SingleLineInput from "../Search/SingleLineInput";
import Heading from "../Text/Heading";
import { createExternalResource, createResourceChunksUsingKey } from "@/app/api/folder";
import { useSession } from "next-auth/react";
import { uploadFileToS3 } from "@/app/api/s3";

export default function AddNewResource({folderId}: {folderId: number}) {

    const {data: session, status} = useSession();

    const [input, setInput] = useState<CreateNewResourceDto>({
        id: null,
        name: "",
        type: "",
        folderId: folderId,
        contentType: "",
        fileSize: 0,
        rtfContent: ""

    })

    const [file, setFile] = useState<File>();

    useEffect(() => {
        if (!file) return
        setInput((old) => {return {
            ...old,
            type: file.type,
            name: file.name.split(".").at(0)
            
        }})
        console.log(input)
    }, [file])

    const submitResource = async () => {
        const response = await createExternalResource(input, session?.id_token);
        if (response && file) {
            await uploadFileToS3(file, response.link, response.key);
            if (file.type === "application/pdf") {
                await createResourceChunksUsingKey(response.key, session?.id_token);
            }
        }

    }

    
    return (
        <div className="p-3">
            <Heading text="Add New Documents"/>
            <SingleLineInput value={input.name} onChange={(event) => { setInput((old) => { return { ...old, name: event }; }); } } promptText={"Enter name of file here"} placeholder={""} minLength={1} maxLength={30}/>
            <FileUpload onChange={(event) => {setFile(event)}}/>

            <DefaultButton text="Submit" clickFunction={() => {submitResource()}}/>
        </div>
        
    )
}