import { SearchQueryParamsDto } from "@/app/api/types";
import { Dispatch, SetStateAction } from "react";

export default function Searchbar({params, setParams}: 
    {params: SearchQueryParamsDto, 
    setParams: Dispatch<SetStateAction<SearchQueryParamsDto>>
}) {

    return (
        <input
            type="search"
            aria-label="Search groups"
            placeholder="Search groups"
            value={params.query ?? ""}
            onChange={(event) => {
                setParams((current) => ({
                    ...current,
                    query: event.target.value,
                    offset: 0,
                    time: new Date().toISOString()
                }));
            }}
            className="bg-container-indent rounded-full w-full py-1.5 px-3"
        />
    )

}