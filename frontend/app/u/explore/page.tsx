"use client"

import { getGroupsPaginated } from "@/app/api/group";
import { GroupThumbnailDto, SearchQueryParamsDto, SearchQueryResultDto } from "@/app/api/types";
import GroupThumbnail from "@/app/Components/Group/GroupThumbnail";
import Searchbar from "@/app/Components/Search/Searchbar";
import Heading from "@/app/Components/Text/Heading";
import DefaultButton from "@/app/Components/Button/DefaultButton";
import { useSession } from "next-auth/react";
import { useEffect, useState } from "react";

export default function ExplorePage() {
    const { data: session, status } = useSession();
    const [params, setParams] = useState<SearchQueryParamsDto>({
        limit: 6,
        offset: 0,
        time: new Date().toISOString(),
        query: "",
        id: null
    });

    const [result, setResult] = useState<SearchQueryResultDto<GroupThumbnailDto>>({
        nextPage: false,
        totalEntries: 0,
        elements: [],
    });
    const [loading, setLoading] = useState(true);
    const [requestFailed, setRequestFailed] = useState(false);

    const [time, setTime] = useState(); // Time

    useEffect(() => {
        if (status === "loading") return;

        const controller = new AbortController();
        setLoading(true);
        const timeout = setTimeout(async () => {
            const response = await getGroupsPaginated(
                params,
                session?.id_token ?? null,
                controller.signal,
            );

            if (controller.signal.aborted) return;
            if (!response) {
                setRequestFailed(true);
            } else {
                setRequestFailed(false);
                setResult((current) => ({
                    ...response,
                    elements: params.offset === 0
                        ? response.elements
                        : [...current.elements, ...response.elements],
                }));
            }
            setLoading(false);
        }, 250);

        return () => {
            clearTimeout(timeout);
            controller.abort();
        };
    }, [params, session?.id_token, status]);

    return (
        <>
            <Heading text="Explore Groups"/>
            <Searchbar params={params} setParams={setParams}/>
            {requestFailed && <p role="alert">Could not load groups. Please try again.</p>}
            {!requestFailed && result.elements.length === 0 && !loading && (
                <p>No groups found.</p>
            )}
            <div className="flex flex-wrap gap-4 py-4">
                {result.elements.map((group) => (
                    <GroupThumbnail key={group.id} group={group}/>
                ))}
            </div>
            {loading && <p>Loading groups...</p>}
            {result.nextPage && !loading && (
                <DefaultButton
                    text="Load more"
                    clickFunction={() => setParams((current) => ({
                        ...current,
                        offset: current.offset + current.limit,
                    }))}
                />
            )}
        </>

    )
}