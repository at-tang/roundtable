import { FolderDetailDto } from "@/app/api/types";

import FolderRoundedIcon from '@mui/icons-material/FolderRounded';
import ExpandMoreRoundedIcon from '@mui/icons-material/ExpandMoreRounded';

import Accordion from '@mui/material/Accordion';
import AccordionActions from '@mui/material/AccordionActions';
import AccordionSummary from '@mui/material/AccordionSummary';
import AccordionDetails from '@mui/material/AccordionDetails';

export default function FolderDetail({folder}: {folder: FolderDetailDto}) {
    return (
        <div className="rounded-lg border border-outline">

            <Accordion>
                <AccordionSummary expandIcon={<ExpandMoreRoundedIcon/>}>
                    <div className="p-3 border-outline border-b bg-container flex gap-3 items-center">
                        <FolderRoundedIcon fontSize="medium" sx={{color: "#56BA70"}}/>
                        <h1>{folder.name}</h1>
                    </div>
                </AccordionSummary>

                <AccordionDetails>
                    {
                        folder.resources.map((resource) => {return (
                            <div key={resource.id}>
                                
                            </div>
                        )})
                    }
                </AccordionDetails>

            </Accordion>




        </div>
    )
}