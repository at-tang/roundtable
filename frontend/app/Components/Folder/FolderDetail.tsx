"use client"

import { FolderDetailDto } from "@/app/api/types";

import FolderRoundedIcon from '@mui/icons-material/FolderRounded';
import ExpandMoreRoundedIcon from '@mui/icons-material/ExpandMoreRounded';

import Accordion from '@mui/material/Accordion';
import AccordionActions from '@mui/material/AccordionActions';
import AccordionSummary from '@mui/material/AccordionSummary';
import AccordionDetails from '@mui/material/AccordionDetails';
import RateReviewRoundedIcon from '@mui/icons-material/RateReviewRounded';
import DefaultButton from "../Button/DefaultButton";
import NoteAddRoundedIcon from '@mui/icons-material/NoteAddRounded';
import EditNoteRoundedIcon from '@mui/icons-material/EditNoteRounded';
import { useState } from "react";
import Dialog from "@mui/material/Dialog";
import DialogContent from "@mui/material/DialogContent";
import AddNewResource from "./AddNewResource";
import Link from "next/link";

import FilePresentOutlinedIcon from '@mui/icons-material/FilePresentOutlined';

export default function FolderDetail({folder}: {folder: FolderDetailDto}) {

    // Popup
    const [newImage, setNewImage] = useState(false);
    const [newRichText, setNewRichText] = useState(false);
    return (
        <div className="rounded-lg border-none border-outline text-text-light">

            <Accordion className="shadow-none text-text-light border-1 border-outline" elevation={0} sx={{"&::before": {display: "none"}}}>
                <AccordionSummary expandIcon={<ExpandMoreRoundedIcon/>} slotProps={{expandIconWrapper: {sx: {order: -1}}}}>
                    <div className=" border-outline flex gap-3 items-center rounded-lg text-text-light w-full pl-3">
                        <FolderRoundedIcon fontSize="medium" sx={{color: "#56BA70"}}/>
                        <h1 className="text-lg">{folder.name}</h1>
                        <div className="flex-1"/>
                        <DefaultButton text="" clickFunction={() => {}}>
                            <RateReviewRoundedIcon/>
                        </DefaultButton>
                        <div className=""/>
                    </div>
                </AccordionSummary>

                <AccordionDetails>
                    <div className="px-6 flex flex-col pb-6">
                    {
                        folder.resources.map((resource, i) => {return (
                            <div key={resource.id} className="text-text-dark">

                                <div className="flex gap-6 py-3">
                                    <FilePresentOutlinedIcon className="text-accent-medium"/>

                                    
                                    <Link href={`/u/resource/view/${resource.id}`}>
                                    <p className="transition-all hover:underline">{resource.name}</p>

                                    </Link>
                                </div>

                                {i != folder.resources.length - 1 && <hr/>}

        
                                
                            </div>
                        )})
                    }
                    </div>


                    <div className="flex justify-center md:gap-6 gap-1.5 flex-col md:flex-row">
                        <DefaultButton text="Add New Documents" clickFunction={() => {setNewImage(true)}}>
                            <NoteAddRoundedIcon/>
                        </DefaultButton>
                        <DefaultButton text="Create RichText Note" clickFunction={() => {setNewRichText(true)}}>
                            <EditNoteRoundedIcon/>
                        </DefaultButton>
                    </div>
                </AccordionDetails>

            </Accordion>


            <Dialog open={newImage} onClose={() => setNewImage(false)}>
                <DialogContent>
                    <AddNewResource folderId={folder.id}/>
                </DialogContent>
            </Dialog>




        </div>
    )
}