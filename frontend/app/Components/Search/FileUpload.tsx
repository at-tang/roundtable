import { ChangeEvent } from "react"

export default function FileUpload(
    {onChange}:
    {
        onChange: (nextValue: File) => any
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
            <input onChange={handleFileChange} type="file" accept=".pdf, image/*"/>
        </div>
    )
}