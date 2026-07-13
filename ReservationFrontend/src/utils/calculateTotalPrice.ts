import { differenceInCalendarDays } from 'date-fns';

type PriceCalcParams = {
    start: string | Date;
    end: string | Date;
    dailyPrice: number;
};

export function calculateTotalPrice({ start, end, dailyPrice }: PriceCalcParams): number {
    const numberOfDays = Math.max(1, differenceInCalendarDays(new Date(end), new Date(start)));
    return numberOfDays * dailyPrice;
}
