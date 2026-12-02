"use client"

export const BUTTON_BASE_CLASS =
    "inline-flex min-h-9 items-center justify-center rounded-md font-semibold transition-colors focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-accent-dark disabled:cursor-not-allowed disabled:opacity-50";

export default function DefaultButton({
    text,
    clickFunction,
}: {
    text: string;
    clickFunction: () => void;
}) {
    return (
        <button
            type="button"
            onClick={clickFunction}
            className={`${BUTTON_BASE_CLASS} bg-accent-medium px-3 py-1.5 text-white hover:bg-accent-dark`}
        >
            {text}
        </button>
    )

}