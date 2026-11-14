import { Component, computed, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { IconDefinition } from '@fortawesome/fontawesome-svg-core';
import {
  faArrowRight,
  faBookOpen,
  faCalendarCheck,
  faChalkboardTeacher,
  faCircleCheck,
  faClipboardCheck,
  faFileLines,
  faGraduationCap,
  faMoneyBillWave,
  faPenToSquare,
  faSchool,
  faShieldHalved,
  faSignInAlt,
  faUserGraduate,
  faUsers,
  faWallet,
} from '@fortawesome/free-solid-svg-icons';
import { TranslateModule } from '@ngx-translate/core';

import { AccountService } from 'app/core/auth/account.service';
import { Authority } from 'app/shared/jhipster/constants';
import { TranslateDirective } from 'app/shared/language';

interface HomeModule {
  key: string;
  route: string;
  icon: IconDefinition;
  tone: string;
}

interface HomeFeature {
  key: string;
  icon: IconDefinition;
}

const ADMIN_MODULES: HomeModule[] = [
  { key: 'eleve', route: '/eleve', icon: faUserGraduate, tone: 'blue' },
  { key: 'enseignant', route: '/enseignant', icon: faChalkboardTeacher, tone: 'violet' },
  { key: 'classe', route: '/classe', icon: faSchool, tone: 'teal' },
  { key: 'emploiDuTemps', route: '/emploi-du-temps', icon: faCalendarCheck, tone: 'indigo' },
  { key: 'matiere', route: '/matiere', icon: faBookOpen, tone: 'amber' },
  { key: 'inscription', route: '/inscription', icon: faClipboardCheck, tone: 'cyan' },
  { key: 'note', route: '/note', icon: faPenToSquare, tone: 'rose' },
  { key: 'bulletin', route: '/bulletin', icon: faFileLines, tone: 'indigo' },
  { key: 'absence', route: '/absence', icon: faCalendarCheck, tone: 'orange' },
  { key: 'paiement', route: '/paiement', icon: faMoneyBillWave, tone: 'green' },
  { key: 'comptes', route: '/user-management', icon: faUsers, tone: 'violet' },
];

@Component({
  selector: 'jhi-home',
  templateUrl: './home.html',
  styleUrl: './home.scss',
  imports: [TranslateDirective, TranslateModule, RouterLink, FontAwesomeModule],
})
export default class Home {
  readonly account = inject(AccountService).account;

  /** Prénom de l'utilisateur connecté, avec le login en repli si le prénom est absent. */
  readonly displayName = computed(() => {
    const account = this.account();
    const firstName = account?.firstName?.trim() ?? '';
    return firstName !== '' ? firstName : (account?.login ?? '');
  });

  readonly faSchool = faSchool;
  readonly faCircleCheck = faCircleCheck;
  readonly faArrowRight = faArrowRight;
  readonly faSignInAlt = faSignInAlt;
  readonly faGraduationCap = faGraduationCap;
  readonly faUsers = faUsers;

  readonly modules = computed<HomeModule[]>(() => {
    const authorities = this.account()?.authorities ?? [];
    if (authorities.includes(Authority.ADMIN) || authorities.includes(Authority.DIRECTION)) {
      return ADMIN_MODULES;
    }
    if (authorities.includes(Authority.PROFESSEUR)) {
      return [
        { key: 'profClasses', route: '/mon-espace', icon: faUsers, tone: 'blue' },
        { key: 'note', route: '/mon-espace', icon: faPenToSquare, tone: 'rose' },
        { key: 'timetable', route: '/mon-espace', icon: faCalendarCheck, tone: 'teal' },
      ];
    }
    if (authorities.includes(Authority.PARENT)) {
      return [
        { key: 'parentNotes', route: '/mon-espace', icon: faFileLines, tone: 'indigo' },
        { key: 'paiement', route: '/mon-espace', icon: faMoneyBillWave, tone: 'green' },
        { key: 'timetable', route: '/mon-espace', icon: faCalendarCheck, tone: 'teal' },
      ];
    }
    if (authorities.includes(Authority.ELEVE)) {
      return [
        { key: 'studentNotes', route: '/mon-espace', icon: faFileLines, tone: 'indigo' },
        { key: 'timetable', route: '/mon-espace', icon: faCalendarCheck, tone: 'teal' },
      ];
    }
    return [];
  });

  readonly features: HomeFeature[] = [
    { key: 'students', icon: faUsers },
    { key: 'teaching', icon: faGraduationCap },
    { key: 'finance', icon: faWallet },
    { key: 'security', icon: faShieldHalved },
  ];

  private readonly router = inject(Router);

  login(): void {
    this.router.navigate(['/login']);
  }
}
