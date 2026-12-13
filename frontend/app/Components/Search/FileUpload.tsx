import { ChangeEvent } from "react"

export default function FileUpload(
    {onChange, accepts = ".pdf image/*"}:
    {
        onChange: (nextValue: File) => any,
        accepts?: string
    }
) {
    const handleFileChange = (event: ChangeEvent<HTMLInputElement>) => {
        const file = event.target.files[0];
        if (file) {
            onChange(file);
        }
    }
    return (
        <div>
            <input onChange={handleFileChange} type="file" accept={accepts}/>
        </div>
    )
}