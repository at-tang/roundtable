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
        <div className="flex flex-col h-full">

            {resource &&
            <div className="flex flex-col h-full">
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
                <main className="flex flex-col flex-1 md:flex-row gap-6">
                    <div className="flex flex-col flex-1">
                        {resource.type == "application/pdf" && 
                        <div className="w-full h-full rounded-lg">
                            <PDFViewer src={resource.link} theme={{accent: "#56ba70", preference: "light", light: {border: "#000000", "page-background": "#f7f9fa", text: "#78909c"}}}  className="bg-white text-text-"/>

                        </div>
                        }
                    </div>

                    <section className="h-48 rounded-lg border border-outline bg-container p-3 md:p-6 md:h-full w-full md:w-96">
                        <p>ROUNDTABLE AI ASSISTANT</p>

                    </section>  
                </main>              
            </div>



            }


        </div>
    )

}