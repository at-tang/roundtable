"use client"

import { getResourceDetail } from "@/app/api/folder";
import { ResourceDetailDto } from "@/app/api/types";
import DefaultButton from "@/app/Components/Button/DefaultButton";
import Heading from "@/app/Components/Text/Heading";
import dynamic from "next/dynamic";
import { useSession } from "next-auth/react";
import { useParams, useRouter } from "next/navigation";
import { Suspense, useEffect, useState } from "react";

import KeyboardBackspaceRoundedIcon from '@mui/icons-material/KeyboardBackspaceRounded';
import FolderRoundedIcon from '@mui/icons-material/FolderRounded';
import AIQuery from "./AIQuery";

const PDFViewer = dynamic(
    () => import("@embedpdf/viewer-react").then((module) => module.PDFViewer),
    { ssr: false }
);

export default function ResourceView() {
    return (
        <Suspense>
            <ResourceViewMain/>

        </Suspense>
    )
}


function ResourceViewMain(
    {}:
    {

    }
) {

    const params = useParams<{id: string}>();
    const {data: session, status} = useSession();
    const router = useRouter();
    const [resource, setResource] = useState<ResourceDetailDto>();

    useEffect(() => {
        if (status === "loading") return
        retrieveResource();

    }, [status])

    const retrieveResource = async () => {
        const response = await getResourceDetail(Number(params.id), session?.id_token);
        setResource(response)
        
    }



    return (
        <div className="flex h-full min-h-0 min-w-0 flex-col overflow-hidden">

            {resource &&
            <div className="flex h-full min-h-0 min-w-0 flex-col overflow-hidden">
                <header className="flex items-center gap-3 mb-3">
                    <DefaultButton clickFunction={() => {router.push(`/u/group/${resource.groupId}/home`)}}>
                        <KeyboardBackspaceRoundedIcon/>
                        
                        Go back
                    </DefaultButton>

                    <DefaultButton clickFunction={() => {}}>
                        <FolderRoundedIcon/>
                        Table of Contents
                    </DefaultButton>
                </header>

                <div className="mb-3"/>
                <Heading text={`${resource.name}`}/>

                <main className="flex min-h-0 min-w-0 flex-1 flex-col gap-6 overflow-hidden md:flex-row">
                    <div className="flex min-h-0 min-w-0 flex-1 flex-col overflow-hidden">
                        {resource.type == "application/pdf" && 
                        <div className="h-full min-h-0 min-w-0 w-full overflow-hidden rounded-lg">
                            <PDFViewer src={resource.link} theme={{accent: "#56ba70", preference: "light", light: {border: "#c6cacc", "page-background": "#f7f9fa", text: "#78909c"}}}  className="bg-white border-outl"/>

                        </div>
                        }
                    </div>

                    <div className="h-48 min-h-0 min-w-0 w-full shrink-0 overflow-hidden transition-all md:h-full md:w-96">
                        <AIQuery resource={resource}/>
                    </div>

                    


                </main>              
            </div>



            }


        </div>
    )

}