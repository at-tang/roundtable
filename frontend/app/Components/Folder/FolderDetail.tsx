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

export default function FolderDetail({folder}: {folder: FolderDetailDto}) {
    return (
        <div className="rounded-lg border-none border-outline text-text-light">

            <Accordion className="shadow-none text-text-light border-1 border-outline" elevation={0} sx={{"&::before": {display: "none"}}}>
                <AccordionSummary expandIcon={<ExpandMoreRoundedIcon/>}>
                    <div className=" border-outline flex gap-3 items-center rounded-lg text-text-light w-full">
                        <FolderRoundedIcon fontSize="medium" sx={{color: "#56BA70"}}/>
                        <h1 className="text-lg">{folder.name}</h1>
                        <div className="flex-1"/>
                        <DefaultButton text="" clickFunction={() => {}}>
                            <RateReviewRoundedIcon/>
                        </DefaultButton>
                        <div className="mr-1.5"/>
                    </div>
                </AccordionSummary>

                <AccordionDetails>
                    {
                        folder.resources.map((resource) => {return (
                            <div key={resource.id}>
                                
                            </div>
                        )})
                    }
                    <div className="flex justify-center">
                        <DefaultButton text="Add New Resource" clickFunction={() => {}}>
                            <NoteAddRoundedIcon/>
                        </DefaultButton>
                    </div>
                </AccordionDetails>

            </Accordion>




        </div>
    )
}