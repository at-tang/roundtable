export async function uploadFileToS3(file: File, uploadUrl: string) {
    /*
    Uploads a file to the S3 instance

    Pre-condition:
        uploadUrl - is a valid AWS S3 upload link
    */

    const uploadResponse = await fetch(uploadUrl, {
        method: 'PUT',
        headers: {
        'Content-Type': file.type,
        },
        body: file,
    });

    if (!uploadResponse.ok) {
        throw new Error('Failed to upload file directly to S3.');
    }
    
}