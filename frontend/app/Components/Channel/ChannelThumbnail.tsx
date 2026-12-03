import { ChannelThumbnailDto } from '@/app/api/types';
import QuestionAnswerRoundedIcon from '@mui/icons-material/QuestionAnswerRounded';
import MoreVertRoundedIcon from '@mui/icons-material/MoreVertRounded';

export default function ChannelThumbnail({channel}: {channel: ChannelThumbnailDto}) {
    return (
        <button className="flex gap-6 text-accent-medium w-full hover:cursor-pointer">
            <div className="flex gap-6 transition hover:scale-102 font-bold">
                <QuestionAnswerRoundedIcon/>
                <p>{channel.name}</p>

                


            </div>

            <div className="flex-1"/>
            <MoreVertRoundedIcon/>


        </button>
    )

}