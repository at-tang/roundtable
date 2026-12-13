"use client"

import { ResourceDetailDto } from "@/app/api/types";
import DefaultButton from "@/app/Components/Button/DefaultButton";
import { useEffect, useState } from "react";

import AssistantRoundedIcon from '@mui/icons-material/AssistantRounded';
import TravelExploreRoundedIcon from '@mui/icons-material/TravelExploreRounded';
import { answerUserQuery, ChatRequestDto } from "@/app/api/ai";

import FindInPageOutlinedIcon from '@mui/icons-material/FindInPageOutlined';
import RuleFolderOutlinedIcon from '@mui/icons-material/RuleFolderOutlined';
import { useSession } from "next-auth/react";
import HourglassTopRoundedIcon from '@mui/icons-material/HourglassTopRounded';

import Markdown from 'react-markdown'
import remarkGfm from "remark-gfm"

interface Message {
    content: String,
    isAI: boolean
}

export default function AIQuery({resource}: {resource: ResourceDetailDto}) {

    const {data: session, status} = useSession();

    const [submit, setSubmit] = useState(true);

    const [messageHistory, setMessageHistory] = useState<Message[]>([]);

    const [chatRequest, setChatRequest] = useState<ChatRequestDto>({
        question: "",
        includeFolder: false,
        id: resource.id
    })

    const retrieveAIResponse = async () => {
        if (!submit) return

        setMessageHistory((old) => {return [...old, {content: chatRequest.question, isAI: false}]});
        setChatRequest((old) => {return {...old, question: ""}})
        
        setSubmit(false)

        const response = await answerUserQuery(chatRequest, session?.id_token);
        if (!response) console.error("No response given")
        if (response) {
            setMessageHistory((old) => {return [...old, {content: response?.response, isAI: true}]});
        }

        

        setSubmit(true)

    }

    useEffect(() => {
        console.log(chatRequest)
    }, [chatRequest])

    return (

            <section className="flex h-full min-h-0 min-w-0 w-full flex-col overflow-hidden rounded-lg border border-outline p-3 md:p-6">
                 <p>ROUNDTABLE AI ASSISTANT</p>
                 <div className="flex min-h-0 min-w-0 flex-1 flex-col overflow-y-auto py-3 scrollbar-none gap-3">
                    <div className="flex-1"/>

                    {messageHistory.length !== 0 &&
                        messageHistory.map((message) => {return (
                            <div key={message.content} className="w-full min-w-0 flex p-1.5">
                                {!message.isAI &&
                                <div className="flex w-full">
                                    <div className="flex-1"/>
                                    <div className="flex-1 bg-accent-medium text-white py-1.5 px-3 rounded-lg text-right min-w-16 w-max">
                                        {message.content}
                                    </div>
                                </div>
                                }

                                {message.isAI &&
                                <div>
                                    <p>AI RESPONSE</p>
                                    <div className="h-px bg-outline mb-3"/>
                                    <Markdown 
                                    components={{
                                        p: ({ children }) => <p className="mb-4 last:mb-0" >{children}</p>,
                                        ul: ({ children }) => <ul className="list-disc pl-5 mb-3 space-y-1">{children}</ul>,
                                        ol: ({ children }) => <ol className="list-decimal pl-5 mb-3 space-y-1">{children}</ol>,
                                        li: ({ children }) => <li className="leading-relaxed">{children}</li>,
                                        h1: ({ children }) => <h1 className="text-lg font-bold mt-4 mb-2">{children}</h1>,
                                        h2: ({ children }) => <h2 className="text-base font-bold mt-4 mb-2">{children}</h2>,
                                        h3: ({ children }) => <h3 className="text-sm font-semibold mt-3 mb-1">{children}</h3>,
                                    }}
                                    remarkPlugins={[remarkGfm]}>{message.content}</Markdown>
                                </div>
                                    
                                }

                                
          
             
                            </div>
                        )})
                    }

                    {messageHistory.length === 0 &&
                    <div className="flex justify-center flex-col items-center px-6 text-center">
                        <div className="text-[120px] text-text-light"><TravelExploreRoundedIcon fontSize="inherit" className="text-text-light"/></div>
                        <p>You can use Roundtable's built-in AI features to answer specific queries about this resource or its folder, as well as generate quizzes.</p>
                    </div>

                    }
                    <div className="flex-1"/>

                 </div>
                 
                 <textarea 
                 value={chatRequest.question}
                 onChange={(e) => {setChatRequest((old) => {return {...old, question: e.target.value}})}}
                 className="h-24 w-full bg-container border border-outline shadow-md/5 rounded-lg p-3 mb-1.5"
                 placeholder="Enter your query here..."
                 >
                 </textarea>

                 <div className="flex">
                    <DefaultButton clickFunction={() => {
                        if (chatRequest.includeFolder) {
                            setChatRequest((old) => {return {...old, includeFolder: false, id: resource.id}})
                            
                        }
                        else {
                            setChatRequest((old) => {return {...old, includeFolder: true, id: resource.folderId}})
                        }
                    
                    }}>
                        {chatRequest.includeFolder && 
                        <div className="flex gap-3">
                            <RuleFolderOutlinedIcon/>
                            Include Folder
                        </div>}

                        {!chatRequest.includeFolder &&
                        <div className="flex gap-3">
                            <FindInPageOutlinedIcon/>
                            Resource
                        </div>}
                    </DefaultButton>
                    <div className="flex-1"/>
                    <DefaultButton clickFunction={() => {retrieveAIResponse()}}>
                        
                        {(submit ? <AssistantRoundedIcon /> : <HourglassTopRoundedIcon className="animate-spin"/> )}
                        {(submit ? "Submit" : "Loading")}
                    </DefaultButton>
                 </div>

             </section>  


    )

} 