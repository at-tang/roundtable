"use client"

import { ReactNode } from "react";

export const BUTTON_BASE_CLASS =
    "inline-flex min-h-9 items-center justify-center rounded-md font-semibold transition-colors focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-accent-dark disabled:cursor-not-allowed disabled:opacity-50";

export default function DefaultButton({
    text = "",
    clickFunction,
    disabled = false,
    children
}: {
    text?: string;
    clickFunction: () => void;
    disabled?: boolean;
    children?: ReactNode
}) {
    return (
        <button
            type="button"
            onClick={clickFunction}
            disabled={disabled}
            className={`${BUTTON_BASE_CLASS} bg-accent-medium px-3 py-1.5 text-white hover:bg-accent-dark hover:cursor-pointer flex items-center justify-center gap-3`}
        >
            
            {children}
            {text}
        </button>
    )

}