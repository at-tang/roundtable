import CircularProgress from "@mui/material/CircularProgress";

export default function LoadingScreen() {
    return (
    <div className="h-full w-full flex-1 flex items-center justify-center">
        <CircularProgress sx={{color: '#56BA70'}}aria-label="Loading…" />

    </div>

    )
}
