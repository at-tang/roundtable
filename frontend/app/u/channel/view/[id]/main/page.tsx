"use client"
import { createMessage, getChannelDetails, getLatestPinnedMessageByChannel, getMessagesPaginated } from "@/app/api/channel";
import type { ChannelDetailDto, CreateMessageDto, MessageDto, SearchQueryParamsDto, SearchQueryResultDto } from "@/app/api/types";
import DefaultButton from "@/app/Components/Button/DefaultButton";
import LoadingScreen from "@/app/Components/Loading/LoadingScreen";
import { RichTextEditor } from "@/app/Components/RichTextEditor/RichTextEditor";
import Heading from "@/app/Components/Text/Heading";
import { useSession } from "next-auth/react";
import { useParams, useRouter } from "next/navigation";
import { Suspense, useEffect, useLayoutEffect, useRef, useState } from "react";
import { Client } from "@stomp/stompjs"
import MessageDetails from "@/app/Components/Message/MessageDetails";
import PriorityHighRoundedIcon from '@mui/icons-material/PriorityHighRounded';
import Tooltip from "@mui/material/Tooltip";
import ArrowBackRoundedIcon from '@mui/icons-material/ArrowBackRounded';
import AddCommentRoundedIcon from '@mui/icons-material/AddCommentRounded';
import FavoriteIcon from '@mui/icons-material/Favorite';
import AssistantPhotoIcon from '@mui/icons-material/AssistantPhoto';
import EndLoader from "@/app/Components/EndLoader/EndLoader";
import QuestionAnswerRoundedIcon from '@mui/icons-material/QuestionAnswerRounded';
import Image from "next/image";

export default function MainChannelView() {
    return (
        <Suspense>
            <MainChannel/>
        </Suspense>
    )
}

function MainChannel() {
    const {data: session, status} = useSession();
    const params = useParams<{id: string}>();
    const router = useRouter();
    const clientRef = useRef<Client | null>(null);

    const [loading, setLoading] = useState(true);

    const [channel, setChannel] = useState<ChannelDetailDto>();
    const [messages, setMessages] = useState<MessageDto[]>([]);
    const [pinnedMessages, setPinnedMessages] = useState<MessageDto[]>([]);

    const [scrollLevel, setScrollLevel] = useState(0);
    const chatContainerRef = useRef<HTMLSectionElement | null>(null);
    const bottomRef = useRef<HTMLDivElement | null>(null);
    const prependAnchorRef = useRef<{ id: number; top: number } | null>(null);
    const skipNextMessageAutoScrollRef = useRef(false);
    const isLoadingOlderRef = useRef(false);
    const [bottomVisible, setBottomVisible] = useState(false);
    const [initialMessagesLoaded, setInitialMessagesLoaded] = useState(false);

    const [query, setQuery] = useState<SearchQueryParamsDto>({
        limit: 20,
        offset: 0,
        query: "",
        time: new Date().toISOString(),
        id: Number(params.id)
    });
    const [latestSearchResult, setLatestSearchResult] = useState<SearchQueryResultDto<MessageDto>>({
        elements: [],
        nextPage: true,
        totalEntries: -1
    });


    const [userMessage, setUserMessage] = useState<CreateMessageDto>({
        content: "",
        channelId: Number(params.id),
        pinned: false
    });


    // WebSockets / STOMP :======================================================
    // Loading new messages as they come in

    useEffect(() => {
        if (status !== "authenticated" || !session?.id_token) return;
        const brokerURL = process.env.NEXT_PUBLIC_WEBSOCKET;


        const client = new Client({
            brokerURL,
            connectHeaders: {
                Authorization: `Bearer ${session.id_token}`
            },
            onStompError: (frame) => {
                console.error("STOMP connection rejected:", frame.headers.message);
            },
            onWebSocketError: (event) => {
                console.error("WebSocket connection failed:", event);
            },
            onConnect: () => {
                client.subscribe(`/private/topic/channel/${params.id}`, (message) => {
                    const msg: MessageDto = JSON.parse(message.body);
                    setMessages((old) => {return [...old, msg]})
                })
            }
        })

        clientRef.current = client;
        client.activate();

        return () => {
            void client.deactivate();
            clientRef.current = null;
        }
        
    }, [status, session?.id_token, params.id])

    useEffect(() => {
        if (skipNextMessageAutoScrollRef.current) {
            skipNextMessageAutoScrollRef.current = false;
        } else if (scrollLevel < 80) {
            bottomRef.current?.scrollIntoView({ block: "end" }); 
        }
        console.log(messages)
    }, [messages])

    // Initial Load :==============================================================

    // Initial Call
    useEffect(() => {
        if (status === 'loading') return
        if (loading === false) return
        setupChannelContent();
        setLoading(false);
        
        
    }, [session, status])


    useEffect(() => {
        if (initialMessagesLoaded) {
            bottomRef.current?.scrollIntoView({ block: "end" });
        }
    }, [initialMessagesLoaded])

    // Actual function making the API calls
    const setupChannelContent = async () => {
        /*
        Initial load operation that extracts all necessary data

        Currently three separate API calls for simplicity
        May eventually bundle this into one API call
        */
        const channelDetails: ChannelDetailDto | undefined = await getChannelDetails(Number(params.id), session?.id_token);
        const pinnedMessage: MessageDto[] | undefined = await getLatestPinnedMessageByChannel(Number(params.id), session?.id_token);
        const oldMessageBatch: SearchQueryResultDto<MessageDto> | undefined = await getMessagesPaginated(query, session?.id_token);

        setQuery((old: SearchQueryParamsDto) => {return {...old, offset: query.offset + query.limit}});
        setLatestSearchResult((oldMessageBatch));

        setChannel(channelDetails);
        setPinnedMessages(pinnedMessage);
        setMessages(messages.concat(oldMessageBatch?.elements));
        setInitialMessagesLoaded(true);

    }

    // Retrieving older posts :======================================================

    // Making sure when loading older posts that user stays on the 
    // same scroll level 
    useLayoutEffect(() => {
        const anchor = prependAnchorRef.current;
        const container = chatContainerRef.current;
        if (!anchor || !container) return;

        prependAnchorRef.current = null;
        const message = container.querySelector<HTMLElement>(
            `[data-message-id="${anchor.id}"]`,
        );
        if (!message) return;

        container.scrollTop += message.getBoundingClientRect().top - anchor.top;
        skipNextMessageAutoScrollRef.current = true;
    }, [messages])


    const retrieveOlderPosts = async () => {
        if (!initialMessagesLoaded || !latestSearchResult.nextPage || isLoadingOlderRef.current) return;

        isLoadingOlderRef.current = true;
        try {
            const newMessages = await getMessagesPaginated(query, session?.id_token);
            if (!newMessages) return;

            const container = chatContainerRef.current;
            if (container) {
                const containerBounds = container.getBoundingClientRect();
                const visibleMessage = Array.from(
                    container.querySelectorAll<HTMLElement>("[data-message-id]"),
                ).find((message) => {
                    const bounds = message.getBoundingClientRect();
                    return bounds.bottom > containerBounds.top && bounds.top < containerBounds.bottom;
                });

                if (visibleMessage) {
                    prependAnchorRef.current = {
                        id: Number(visibleMessage.dataset.messageId),
                        top: visibleMessage.getBoundingClientRect().top,
                    };
                }
            }

            setMessages((old) => [...newMessages.elements, ...old]);
            setQuery((old) => ({ ...old, offset: old.offset + old.limit }));
            setLatestSearchResult(newMessages);
        } finally {
            isLoadingOlderRef.current = false;
        }
    }



    const handleSubmitMessage = async () => {
        const response = await createMessage(userMessage, session?.id_token);
        setUserMessage((old => {return {...old, content: "", pinned: false}})) // reset
    }

    const handleScroll = () => {
        const container = chatContainerRef.current;
        if (!container) return;

        setScrollLevel(container.scrollHeight - container.scrollTop - container.clientHeight)
    }

    return (
        <div className="flex flex-col h-full w-full">
            <div className="w-48">
                <DefaultButton text="" clickFunction={() => {
                    if (channel?.folderId === null) router.push(`/u/group/${channel.groupId}/home`)
                    else router.push(`/u/folder/view/${channel?.folderId}`)
                }}>
                    <ArrowBackRoundedIcon/>
                    Back to Group
                </DefaultButton>
            </div>
            <div className="mb-6"/>
            

            <main className="flex min-h-0 flex-1 gap-6">
                <div className="flex min-h-0 w-full flex-1 flex-col">
                    <Heading text={channel?.name}/>
                    {/* Messages */}

                    <div className="max-h-30 shrink-0 overflow-y-scroll scrollbar-none">
                        {pinnedMessages.map((message) => {return (
                            <div key={message.id} data-message-id={message.id}>
                                <MessageDetails message={message}/>

                            </div>
                        )})}
                    </div>

                    <div className="h-[1px] bg-outline my-1.5"/>

                    <section onScroll={handleScroll} ref={chatContainerRef} className="mb-1.5 flex min-h-0 w-full flex-1 flex-col gap-2 overflow-y-auto">
                        <EndLoader onVisible={retrieveOlderPosts}/>
                        {messages.map((message) => {return (
                            <div key={message.id} data-message-id={message.id} className="w-full min-w-0 max-w-120">
                                <MessageDetails message={message}/>

                            </div>
                        )})}
                        <div ref={bottomRef} className="h-0.5"/>
                    </section>

                    {/* Editor */}

                    <section
                        className="mb-3 flex w-full shrink-0 bg-gray-200"
                        onKeyDown={(event) => {
                            if (event.shiftKey && event.key === "Enter") {
                                event.preventDefault();
                                void handleSubmitMessage();
                            }
                        }}
                    >
                        <RichTextEditor autoGrow value={userMessage.content} onChange={(e) => {setUserMessage((old) => {return {...old, content: e}})}}/>
                        
                    </section>

                    {/* Menu */}

                    <section className="flex gap-3">
                        <DefaultButton text="Submit Message" clickFunction={() => {handleSubmitMessage()}}>
                            <AddCommentRoundedIcon/>
                        </DefaultButton>

                        <Tooltip title="Pin this message?" className="bg-accent-medium font-questrial" placement="top">
                            <button onClick={() => {setUserMessage((old) => {return {...old, pinned: !userMessage.pinned}})} } className={(((userMessage.pinned === true) ? " bg-yellow-400 text-white " : " bg-container-indent ") + " w-10 h-10 flex items-center justify-center rounded-lg transition-all hover:cursor-pointer hover:scale-102" )}>
                                
                                <PriorityHighRoundedIcon fontSize="medium"/>
                            </button>
                        </Tooltip>

                        <div className="flex-1"/>

                        <DefaultButton clickFunction={() => {}}>
                                <FavoriteIcon/>
                        </DefaultButton>

                        <DefaultButton clickFunction={() => {}}>
                                <AssistantPhotoIcon/>
                        </DefaultButton>
                    </section>
                </div>

                <div className=" hidden w-100 lg:flex flex-col h-full">
                    <div className="rounded-lg p-6 bg-container text-text-dark border-outline h-full flex flex-col">
                        <div className="mb-6 flex gap-3 items-center">
                            <Image src={channel?.groupProfilePicture || "/profile_picture_placeholder.png"} alt="Group Profile Picture" width={512} height={512} className="w-12 h-12 rounded-full border-2 border-outline"/>
                            <p className="text-xl font-bold">{channel?.groupName || "Loading..."}</p>

                        </div>


                        <p className="mb-6">ABOUT THIS CHANNEL</p>
                        <div className="flex-1 editor-classes overflow-y-scroll mb-3">
                            <div dangerouslySetInnerHTML={{__html: channel?.description}}/>

                        </div>
                                                

                        <div className="p-3 h-32 bg-accent-medium text-white bg-linear-to-br from-accent-medium from-30% to-accent-dark rounded-lg flex flex-col gap-0">
                            <div className="flex h-18 bg-accent-medium">
                                <div className="text-6xl"><QuestionAnswerRoundedIcon fontSize="inherit"/></div>
                                <div className="flex-1"/>
                                <div className="text-6xl self-end font-bold">{channel?.totalMessages}</div>
                            </div>

                            <p className="text-2xl text-end">Total Messages</p>




                        </div>

                        <div className="h-3"/>

                        <div className="rounded-lg bg-accent-medium p-3 text-white font-bold text-center">
                            Last Update: {(messages.length !== 0) ? new Date(messages.at(-1).dateCreated).toDateString() : "Waiting"}
                        </div>
                    </div>

                    <div className="flex-1">

                    </div>



                </div>
            </main>




            

        </div>
    )

}