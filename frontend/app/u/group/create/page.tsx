"use client"

import { createGroup } from "@/app/api/group";
import { CreateGroupDto } from "@/app/api/types";
import DefaultButton from "@/app/Components/Button/DefaultButton";
import { RichTextEditor } from "@/app/Components/RichTextEditor/RichTextEditor";
import SingleLineInput from "@/app/Components/Search/SingleLineInput";
import Heading from "@/app/Components/Text/Heading";
import { useSession } from "next-auth/react";
import Quill from "quill/core";
import Editor from "quill/core/editor";
import { useEffect, useState } from "react";
import ReactQuill from "react-quill-new";
import "react-quill-new/dist/quill.snow.css";
import DOMPurify from 'dompurify';
import { useRouter } from "next/navigation";

export default function CreateGroupPage() {

    const {data: session, status} = useSession();
    const router = useRouter();

    const submitNewGroup = async () => {
        const response = await createGroup({...userInput, description: DOMPurify.sanitize(userInput.description)}, session?.id_token);
        router.push(`/u/group/${response}/home`);
        
    }
    useEffect(() => {
        console.log(session)

    }, [session, status])

    const [userInput, setUserInput] = useState<CreateGroupDto>({
        name: "",
        description: ""
    });

    useEffect(() => {
        console.log(userInput);

    }, [userInput])


    return (
        <div className="flex flex-col h-full">
            <Heading text={`Create A New Group`}/>


            <SingleLineInput 
            value={userInput.name}
            promptText="Group Name"
            onChange={(e) => {setUserInput((old: CreateGroupDto) => {return {...old, name: e}})}}
            placeholder="Enter your new group's title here"
            minLength={5}
            maxLength={60}
            />

            <div className="mb-6"/>

            <div className="flex min-h-0 flex-1">
            <RichTextEditor
            value={userInput.description}
            onChange={(e) => {setUserInput((old: CreateGroupDto) => {return {...old, description: e}})}}
            disabled={false}
            />

            </div>


            

            <div className="mb-6"/>

            <DefaultButton text="Submit" clickFunction={() => {submitNewGroup()}} />


        </div>
    )
}