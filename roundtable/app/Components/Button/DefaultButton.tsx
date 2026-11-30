export default function DefaultButton({text, click}: {text: string, click: () => any}) {

    return (
        <button className="
        bg-accent-medium hover:bg-accent-dark 
        transition-all hover:cursor-pointer text-white
        rounded-lg font-bold p-2
        ">
            {text}
        </button>
    )

}