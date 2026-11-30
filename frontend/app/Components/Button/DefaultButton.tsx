"use client"

export default function DefaultButton({
    text,
    clickFunction,
}: {
    text: string;
    clickFunction: () => void;
}) {
    return (
        <button onClick={clickFunction} className="
        bg-accent-medium hover:bg-accent-dark 
        transition-all hover:cursor-pointer text-white
        rounded-lg font-bold py-1.5 px-3
        ">
            {text}
        </button>
    )

}