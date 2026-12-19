export interface Vehicle {
  id?: number;
  plate: string;
  brand?: string | null;
  model?: string | null;
  color?: string | null;
  seats?: number | null;
  active: boolean;
  notes?: string | null;
}

export interface Driver {
  id?: number;
  name: string;
  phone: string;
  licenseNumber?: string | null;
  active: boolean;
  notes?: string | null;
}

export interface Person {
  id?: number;
  name: string;
  phone?: string | null;
  department?: string | null;
  employeeNumber?: string | null;
  external: boolean;
  notes?: string | null;
}

export type AssignmentStatus = 'PLANIFIEE' | 'EN_COURS' | 'TERMINEE' | 'ANNULEE';
export type NotificationStatus = 'DESACTIVEE' | 'SIMULEE' | 'ENVOYEE' | 'ECHEC';

export interface AssignmentRequest {
  personId: number | null;
  guestName?: string | null;
  guestPhone?: string | null;
  guestOrganisation?: string | null;
  saveGuest: boolean;
  driverId: number | null;
  vehicleId: number | null;
  date: string;
  time?: string | null;
  pickup?: string | null;
  destination?: string | null;
  notes?: string | null;
  status?: AssignmentStatus;
}

export interface Assignment {
  id: number;
  date: string;
  time: string | null;
  pickup: string | null;
  destination: string | null;
  notes: string | null;
  status: AssignmentStatus;
  personId: number | null;
  personName: string;
  personPhone: string | null;
  personPhoneIntl: string | null;
  personExternal: boolean;
  personOrganisation: string | null;
  guest: boolean;
  driverId: number;
  driverName: string;
  driverPhone: string;
  driverPhoneIntl: string | null;
  vehicleId: number;
  vehicleLabel: string;
  vehiclePlate: string;
  personMessage: string;
  driverMessage: string;
  notificationStatus: NotificationStatus | null;
  notificationInfo: string | null;
  notifiedAt: string | null;
  warnings: string[];
}

export type Provider = 'LOG' | 'TWILIO' | 'HTTP';
export type Channel = 'SMS' | 'WHATSAPP';

export interface Settings {
  companyName: string | null;
  countryCode: string;
  driverTemplate: string;
  personTemplate: string;
  notifyDriverOnAssign: boolean;
  notifyDriverOnUpdate: boolean;
  provider: Provider;
  channel: Channel;
  twilioAccountSid: string | null;
  twilioAuthTokenSet: boolean;
  twilioFrom: string | null;
  httpUrl: string | null;
  httpMethod: string;
  httpContentType: string | null;
  httpBody: string | null;
  httpAuthHeaderSet: boolean;
}

export interface SettingsForm extends Omit<Settings, 'twilioAuthTokenSet' | 'httpAuthHeaderSet'> {
  twilioAuthToken: string;
  clearTwilioAuthToken: boolean;
  httpAuthHeader: string;
  clearHttpAuthHeader: boolean;
}

export interface SendResult {
  status: NotificationStatus;
  info: string;
}
