"use client"

import { GroupThumbnailDto, SearchQueryParamsDto, SearchQueryResultDto } from "@/app/api/types";
import Searchbar from "@/app/Components/Search/Searchbar";
import Heading from "@/app/Components/Text/Heading";
import { useState } from "react";

export default function ExplorePage() {
    const [params, setParams] = useState<SearchQueryParamsDto>({
        limit: 6,
        offset: 0,
        time: "",
        query: "",
        id: 0
    });
    const [result, setResult] = useState<SearchQueryResultDto<GroupThumbnailDto>>({
        nextPage: true,
        elements: []
    })

    return (
        <>
            <Heading text={`Search`}/>
            <Searchbar params={params} setParams={setParams}/>
        </>

    )
}