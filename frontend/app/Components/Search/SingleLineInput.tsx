import { Dispatch, SetStateAction } from "react";

export default function SingleLineInput(
    {promptText, value, onChange, placeholder = "Enter your answer here...", minLength = 5, maxLength = 100}: {
        promptText: string,
        value: string,
        onChange: (nextValue: string) => any,
        placeholder: string
        minLength: number,
        maxLength: number,

    }
) {
    return (
        <div className="flex justify-center items-center">
            <p className="">{promptText}:</p>
            <input
            onChange={(e) => {onChange(e.target.value)}}
            placeholder={placeholder}
            value={value}
            minLength={minLength}
            maxLength={maxLength}
            className="ml-6 px-3 rounded-lg bg-container-indent text-text-dark py-0.5 flex-1"
            />

        </div>
    )
}