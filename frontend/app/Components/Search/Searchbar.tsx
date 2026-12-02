import { SearchQueryParamsDto } from "@/app/api/types";
import { Dispatch, SetStateAction } from "react";

export default function Searchbar({params, setParams}: 
    {params: SearchQueryParamsDto, 
    setParams: Dispatch<SetStateAction<SearchQueryParamsDto>>
}) {

    return (
        <input className="bg-container-indent rounded-full w-full py-1.5">
            Search
        </input>
    )

}