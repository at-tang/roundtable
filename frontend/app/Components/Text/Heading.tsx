export default function Heading({text}: {text: string}) {
    return (
        <>
            <h1 className="text-3xl mb-1.5 lg:mb-3 lg:text-5xl">{text}</h1>
            <div className="h-[0.5] bg-text-light mb-3 lg:mb-6"/>  
        </>
    )
}