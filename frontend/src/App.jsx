import { lazy, Suspense } from "react";
import { Routes, Route } from "react-router-dom";
import { RouteBoundary, RouteLoading } from "./components/RouteLoading";
import { AuthProvider } from "./context/AuthContext";
import { MemberAuthProvider } from "./context/MemberAuthContext";
import ProtectedRoute from "./components/ProtectedRoute";
import MemberProtectedRoute from "./components/public/MemberProtectedRoute";
import Home from "./pages/public/Home";
import Plans from "./pages/public/Plans";
import NotFound from "./pages/public/NotFound";
import RouteAnnouncement from './components/RouteAnnouncement';

const deferred = (load, name) =>
  lazy(() => load().then((module) => ({ default: module[name] })));
const loadAdminPages = () => import("./routes/AdminPages");
const Layout = deferred(loadAdminPages, "Layout");
const Dashboard = deferred(loadAdminPages, "Dashboard");
const Members = deferred(loadAdminPages, "Members");
const Memberships = deferred(loadAdminPages, "Memberships");
const Trainers = deferred(loadAdminPages, "Trainers");
const Payments = deferred(loadAdminPages, "Payments");
const Search = deferred(loadAdminPages, "Search");
const GymTenancy = deferred(loadAdminPages, "GymTenancy");
const GymPayments = deferred(loadAdminPages, "GymPayments");
const loadGymPages = () => import("./routes/GymPages");
const GymDirectory = deferred(loadGymPages, "GymDirectory");
const GymDetail = deferred(loadGymPages, "GymDetail");
const loadAuthPages = () => import("./routes/AuthPages");
const Login = deferred(loadAuthPages, "Login");
const MemberSignup = deferred(loadAuthPages, "MemberSignup");
const MemberLogin = deferred(loadAuthPages, "MemberLogin");
const loadMemberPages = () => import("./routes/MemberPages");
const MemberAccount = deferred(loadMemberPages, "MemberAccount");
const CheckIn = deferred(loadMemberPages, "CheckIn");
const Intelligence = lazy(() => import("./pages/public/Intelligence"));

export default function App() {
  return (
    <AuthProvider>
      <MemberAuthProvider>
        <RouteAnnouncement />
        <RouteBoundary>
          <Suspense fallback={<RouteLoading />}>
            <Routes>
              {/* Public marketplace site - no login required */}
              <Route path="/" element={<Home />} />
              <Route path="/gyms" element={<GymDirectory />} />
              <Route path="/gyms/:id" element={<GymDetail />} />
              <Route path="/plans" element={<Plans />} />
              <Route path="/checkin/:gymId" element={<CheckIn />} />

              {/* Platform member auth + account */}
              <Route path="/signup" element={<MemberSignup />} />
              <Route path="/member-login" element={<MemberLogin />} />
              <Route
                path="/account"
                element={
                  <MemberProtectedRoute>
                    <MemberAccount />
                  </MemberProtectedRoute>
                }
              />

              {/* Staff/admin login */}
              <Route path="/intelligence" element={<MemberProtectedRoute><Intelligence /></MemberProtectedRoute>} />
              <Route path="/login" element={<Login />} />

              {/* Admin panel - everything under /admin, login required */}
              <Route
                path="/admin"
                element={
                  <ProtectedRoute>
                    <Layout />
                  </ProtectedRoute>
                }
              >
                <Route index element={<Dashboard />} />
                <Route path="members" element={<Members />} />
                <Route
                  path="memberships"
                  element={
                    <ProtectedRoute allowedRoles={["Admin"]}>
                      <Memberships />
                    </ProtectedRoute>
                  }
                />
                <Route
                  path="trainers"
                  element={
                    <ProtectedRoute allowedRoles={["Admin"]}>
                      <Trainers />
                    </ProtectedRoute>
                  }
                />
                <Route path="payments" element={<Payments />} />
                <Route path="gym-payments" element={<GymPayments />} />
                <Route path="search" element={<Search />} />
                <Route path="gym-tenancy" element={<ProtectedRoute allowedRoles={["Admin"]}><GymTenancy /></ProtectedRoute>} />
              </Route>
              <Route path="*" element={<NotFound />} />
            </Routes>
          </Suspense>
        </RouteBoundary>
      </MemberAuthProvider>
    </AuthProvider>
  );
}
