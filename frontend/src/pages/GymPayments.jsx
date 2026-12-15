import GymPaymentPanel from '../components/GymPayments';
import {AdminHeader} from '../components/admin/AdminUI';
export default function GymPayments(){return <div><AdminHeader title="Gym payment management" description="Direct-to-gym instructions, audited receiving details and independent transaction verification."/><GymPaymentPanel staff/></div>;}
