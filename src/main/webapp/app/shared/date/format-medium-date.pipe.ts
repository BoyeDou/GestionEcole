import { Pipe, PipeTransform } from '@angular/core';

import dayjs from 'dayjs/esm';

@Pipe({
  name: 'formatMediumDate',
})
export default class FormatMediumDatePipe implements PipeTransform {
  transform(day: dayjs.Dayjs | Date | string | null | undefined): string {
    if (!day) {
      return '';
    }
    const value = dayjs(day);
    return value.isValid() ? value.format('D MMM YYYY') : '';
  }
}
