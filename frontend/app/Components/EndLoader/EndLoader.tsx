import { useEffect, useRef } from "react";
import { useVisibility } from "./useVisibility";

export default function EndLoader(
    {onVisible}: 
    {onVisible: () => any}
) {

    /*
    A component that activates a function
    whenever it is visible on the page.

    Usually placed at the very end of a list
    to load more relevant entries
    */
    
    const loaderRef = useRef(null);
    const loaderVisible = useVisibility(loaderRef);
   /*`
    useEffect(() => {
        if (loaderVisible) onVisible();
    }, [loaderVisible])
    */

    const callbackRef = useRef(onVisible);

    useEffect(() => {
  callbackRef.current = onVisible;
}, [onVisible]);

    useEffect(() => {
    if (!loaderVisible) return;

    let cancelled = false;
    let timeout: ReturnType<typeof setTimeout>;

    const run = async () => {
        try {
        await callbackRef.current();
        } catch (error) {
        console.error("EndLoader callback failed:", error);
        }

        if (!cancelled) {
        timeout = setTimeout(run, 1000); // wait 1 second after each call finishes
        }
    };

    void run(); // run once as soon as it becomes visible

    return () => {
        cancelled = true;
        clearTimeout(timeout);
    };
    }, [loaderVisible]);

    return (
        <div className="h-[1px]" ref={loaderRef}></div>
    )
}