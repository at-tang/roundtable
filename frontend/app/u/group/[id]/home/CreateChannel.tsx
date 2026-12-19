"use client"

import { createChannel } from '@/app/api/channel';
import type { CreateChannelDto } from '@/app/api/types';
import DefaultButton from '@/app/Components/Button/DefaultButton';
import { RichTextEditor } from '@/app/Components/RichTextEditor/RichTextEditor';
import SingleLineInput from '@/app/Components/Search/SingleLineInput';
import Heading from '@/app/Components/Text/Heading';
import AddRoundedIcon from '@mui/icons-material/AddRounded';
import Dialog from '@mui/material/Dialog';
import DialogContent from '@mui/material/DialogContent';
import DialogTitle from '@mui/material/DialogTitle';
import { useSession } from 'next-auth/react';
import { Suspense, useState } from 'react';
export default function CreateChannelButton({groupId}: {groupId: number}) {
    return (
        <Suspense>
            <CreateChannel groupId={groupId}/>
        </Suspense>
    )

}

function CreateChannel({groupId}: {groupId: number}) {
    const {data: session, status} = useSession();
    const [popup, setPopup] = useState(false);
    const [userInput, setUserInput] = useState<CreateChannelDto>({
        id: null,
        name: "",
        description: "",
        groupId,
        type: "default",
        folderId: null,
        totalMessages: 0,
        groupProfilePicture: "",
        groupName: ""

    });

    const createChannelBackend = async () => {
        const response = await createChannel(userInput, session?.id_token);
        console.log(response);
    }
    return (
        <>
            <button 
            onClick={() => {setPopup(true)}}
            className="flex justify-center text-accent-medium w-full gap-3 transition-all hover:cursor-pointer hover:text-accent-dark">
                <div className="flex gap-6 transition hover:scale-102">
                    <AddRoundedIcon fontSize="small"/>
                    CREATE NEW CHANNEL
                </div>

            </button>

            <Dialog open={popup} onClose={() => {setPopup(false)}}>
                <DialogContent>
                    <div className="text-text-light p-3">
                        <Heading text="Create Channel"></Heading>
                        <SingleLineInput maxLength={50} minLength={0} placeholder="Enter the channel title here" promptText="Channel Title" value={userInput.name} onChange={(e) => {return setUserInput((old) => {return {...old, name: e}})}}/>
                        <RichTextEditor value={userInput.description} onChange={(e) => {setUserInput({...userInput, description: e})} }/>
                        <div className="mb-6"/>
                        <div className="flex justify-center">
                            <DefaultButton text="Submit" clickFunction={() => {createChannelBackend()}}/>
                        </div>
                        
                    </div>
                </DialogContent>
            </Dialog>
        </>
    )

}