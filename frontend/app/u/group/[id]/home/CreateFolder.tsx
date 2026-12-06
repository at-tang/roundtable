"use client"

import { useSession } from "next-auth/react";
import { useState } from "react";

import AddRoundedIcon from '@mui/icons-material/AddRounded';
import { CreateFolderDto } from "@/app/api/types";
import Dialog from "@mui/material/Dialog";
import DialogContent from "@mui/material/DialogContent";
import Heading from "@/app/Components/Text/Heading";
import SingleLineInput from "@/app/Components/Search/SingleLineInput";
import DefaultButton from "@/app/Components/Button/DefaultButton";
import { createFolder } from "@/app/api/folder";

export default function CreateFolder({groupId}: {groupId: number}) {
    const {data: session, status} = useSession();
    const [popup, setPopup] = useState(false);   
    const [input, setInput] = useState<CreateFolderDto>({
        name: "",
        description: "",
        groupId: groupId
    }) 

    const handleSubmitFolder = async () => {
        const response = await createFolder(input, session?.id_token);
        setPopup(false)
    }
    
    return (
        <>
            <button 
            onClick={() => {setPopup(true)}}
            className="flex justify-center text-accent-medium w-full gap-3 transition-all hover:cursor-pointer hover:text-accent-dark">
                <div className="flex gap-6 transition hover:scale-102">
                    <AddRoundedIcon fontSize="small"/>
                    CREATE NEW FOLDER
                </div>

            </button>

            <Dialog open={popup} onClose={() => {setPopup(false)}}>
                <DialogContent>
                    <div className="p-3 w-124 md:w-148">
                        <Heading text="Create new Folder"/>
                        <SingleLineInput value={input.name} onChange={(e) => { setInput((old) => { return { ...old, name: e }; }); } } promptText={"Name"} placeholder={"Type your folder's name here"} minLength={0} maxLength={50}/>
                        <div className="mb-6"/>
                        <div className="flex items-center justify-center">
                             <DefaultButton text="Submit" clickFunction={() => {handleSubmitFolder()}}/>

                        </div>
                        
                       
                    </div>
                </DialogContent>
            </Dialog>
        </>
    )
}