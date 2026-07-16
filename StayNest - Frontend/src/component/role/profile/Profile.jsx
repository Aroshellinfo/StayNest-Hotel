import { useNavigate } from "react-router-dom";
import { useDispatch, useSelector } from "react-redux";
import {
  Mail,
  ShieldCheck,
  CalendarDays,
  LogOut,
  BedDouble,
  Utensils,
  Compass,
  Tag,
  Loader2,
} from "lucide-react";
import "./Profile.css";
import { useGetMyProfileQuery, useGetMyBookingsQuery, apiSlice } from "../../../store/apiSlice";
import { selectCurrentUser, logout } from "../../../store/authSlice";


const CATEGORY_META = {
  rooms: { label: "Room", icon: BedDouble },
  dining: { label: "Food & Drinks", icon: Utensils },
  experience: { label: "Experience", icon: Compass },
  offers: { label: "Offer", icon: Tag },
};

function formatDate(value) {
  if (!value) return "—";
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return value;
  return d.toLocaleDateString(undefined, { year: "numeric", month: "short", day: "numeric" });
}

export default function Profile() {
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const { username: fallbackUsername } = useSelector(selectCurrentUser);

  const { data: profile, isLoading: profileLoading, isError: profileError } = useGetMyProfileQuery();
  const { data: bookings = [], isLoading: bookingsLoading } = useGetMyBookingsQuery();

  const handleLogout = () => {
    dispatch(logout());
    dispatch(apiSlice.util.resetApiState());
    navigate("/");
  };

  const initial = (profile?.username || fallbackUsername || "?").charAt(0).toUpperCase();

  return (
    <div className="pf-page">
      <div className="pf-shell">
      
        <section className="pf-account-card">
          <div className="pf-avatar">{initial}</div>

          {profileLoading ? (
            <p className="pf-loading"><Loader2 size={16} className="pf-spin" /> Loading your profile…</p>
          ) : profileError ? (
            <p className="pf-error">Couldn't load your profile. Please try logging in again.</p>
          ) : (
            <>
              <h1 className="pf-username">{profile.username}</h1>
              <span className={`pf-role-badge ${profile.role === "ADMIN" ? "admin" : ""}`}>
                <ShieldCheck size={12} /> {profile.role}
              </span>

              <div className="pf-detail-row">
                <Mail size={14} /> <span>{profile.email}</span>
              </div>
              <div className="pf-detail-row">
                <CalendarDays size={14} /> <span>Member since {formatDate(profile.createdAt)}</span>
              </div>
            </>
          )}

          <button type="button" className="pf-logout" onClick={handleLogout}>
            <LogOut size={14} /> Log out
          </button>
        </section>

        
        <section className="pf-bookings-card">
          <div className="pf-bookings-head">
            <h2>My Bookings</h2>
            <button type="button" className="pf-new-booking" onClick={() => navigate("/booking")}>
              + New Booking
            </button>
          </div>

          {bookingsLoading ? (
            <p className="pf-loading"><Loader2 size={16} className="pf-spin" /> Loading your bookings…</p>
          ) : bookings.length === 0 ? (
            <div className="pf-empty">
              <p>You haven't booked anything yet.</p>
              <button type="button" onClick={() => navigate("/booking")}>Start a booking</button>
            </div>
          ) : (
            <ul className="pf-booking-list">
              {bookings.map((b) => {
                const meta = CATEGORY_META[b.category] || { label: b.category, icon: Tag };
                const Icon = meta.icon;
                const statusClass = (b.status || "").toLowerCase();
                return (
                  <li key={b.id} className="pf-booking-item">
                    <div className="pf-booking-icon">
                      <Icon size={18} />
                    </div>
                    <div className="pf-booking-main">
                      <div className="pf-booking-top">
                        <span className="pf-booking-category">{meta.label}</span>
                        <span className={`pf-status-badge ${statusClass}`}>{b.status}</span>
                      </div>
                      <p className="pf-booking-name">{b.itemName}</p>
                      <p className="pf-booking-dates">
                        <CalendarDays size={12} /> {formatDate(b.checkIn)} &rarr; {formatDate(b.checkOut)}
                      </p>
                    </div>
                    <div className="pf-booking-amount">
                      ${Number(b.amount || 0).toLocaleString()}
                    </div>
                  </li>
                );
              })}
            </ul>
          )}
        </section>
      </div>
    </div>
  );
}