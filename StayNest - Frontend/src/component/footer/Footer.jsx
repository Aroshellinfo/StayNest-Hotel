import { useState } from "react";
import { Link } from "react-router-dom";
import "./Footer.css";
import logoImg from "../../assets/images/logo2.png";

const Footer = () => {
  const [email, setEmail] = useState("");
  const [subscribed, setSubscribed] = useState(false);

  const handleSubscribe = (e) => {
    e.preventDefault();
    if (!email.trim()) return;
    setSubscribed(true);
    setEmail("");
  };

  const year = new Date().getFullYear();

  return (
    <footer className="footer">
      
      

      <div className="footer-divider"></div>

      
      <div className="footer-main">
        
        <div className="footer-col footer-brand">
          <Link to="/">
            <img src={logoImg} alt="StayNest" className="footer-logo" />
          </Link>
          <p className="footer-tagline">
            Considered stays in places worth slowing down for.
          </p>
          
        </div>

        
        <div className="footer-col">
          <h4>Explore</h4>
          <ul>
            <li><Link to="/">Overview</Link></li>
            <li><Link to="/rooms-suites">Rooms &amp; Suites</Link></li>
            <li><Link to="/dining">Food &amp; Drinks</Link></li>
            <li><Link to="/experiences">Experiences</Link></li>
            <li><Link to="/Enquiry">Enquiry</Link></li>
          </ul>
        </div>

        
        <div className="footer-col">
          <h4>Guest Services</h4>
          <ul>
            <li><Link to="/offers">Offers</Link></li>
            <li><Link to="/booking">Book a Stay</Link></li>
            <li><Link to="/login">Login / Join</Link></li>
           
            
          </ul>
        </div>

        
        <div className="footer-col">
          <h4>StayNest</h4>
          <ul>
            <li><a href="/enquiry">Our Story</a></li>
            <li><a href="/enquiry">Contact Us</a></li>
          </ul>
        </div>

        
        <div className="footer-col footer-contact">
          <h4>Reach Us</h4>
          <ul>
            <li>+91 6345256780</li>
            <li>reservations@staynest.com</li>
            <li>24/7 Guest Support</li>
          </ul>
        </div>
      </div>

      <div className="footer-divider"></div>

      
      <div className="footer-bottom">
        <p>© {year} StayNest Hotels. All rights reserved.</p>
        <div className="footer-legal">
          <a href="#">Privacy Policy</a>
          <a href="#">Terms of Use</a>
          <a href="#">Cookie Preferences</a>
          <a href="#">Accessibility</a>
        </div>
      </div>
    </footer>
  );
};

export default Footer;