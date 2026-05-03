import { IRole, NewRole } from './role.model';

export const sampleWithRequiredData: IRole = {
  id: 2153,
  nomrole: 'mélancolique rédaction',
};

export const sampleWithPartialData: IRole = {
  id: 11844,
  nomrole: 'moderne à partir de secouriste',
};

export const sampleWithFullData: IRole = {
  id: 16604,
  nomrole: 'de manière à ce que au-devant terminer',
};

export const sampleWithNewData: NewRole = {
  nomrole: 'plutôt vivace en decà de',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
