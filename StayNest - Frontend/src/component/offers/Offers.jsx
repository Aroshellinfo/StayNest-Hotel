import { useMemo } from "react";
import "./Offers.css";
import { useGetOffersQuery } from "../../store/apiSlice";
import { resolveImageUrl } from "../../constants/apiConstants";
import useBookingNavigate from "../../hooks/useBookingNavigate";

const Offers = () => {
  const { data: offersData, isLoading, isError } = useGetOffersQuery();

  const offers = useMemo(() => {
    if (Array.isArray(offersData)) return offersData;
    if (offersData?.data && Array.isArray(offersData.data)) return offersData.data;
    if (offersData?.content && Array.isArray(offersData.content)) return offersData.content;
    if (offersData?.offers && Array.isArray(offersData.offers)) return offersData.offers;
    return [];
  }, [offersData]);

  const goToBooking = useBookingNavigate();

  const liveOffers = offers.filter((o) => o.status === "Live");

  function handleBook(offer) {
    goToBooking("offers", offer.id);
  }

  return (
    <div className="offers-page">
      <section className="offers-hero">
        <div className="offers-hero-overlay"></div>
        <div className="offers-hero-content">
          <span className="offers-hero-eyebrow">Offers</span>
          <h1>Exclusive Offers</h1>
          <p>
            Thoughtfully designed packages that make every stay a little more
            rewarding.
          </p>
        </div>
      </section>

      <section className="offers-intro">
        <p>
          Whether you're planning a quiet weekend or a longer holiday, our
          current offers are designed to add more value to your stay.
        </p>
      </section>

      {isLoading && <p className="offers-status">Loading offers…</p>}
      {isError && <p className="offers-status">Couldn't load offers right now.</p>}
      {!isLoading && !isError && liveOffers.length === 0 && (
        <p className="offers-status">No live offers right now — check back soon.</p>
      )}

      <section className="offers-list">
        {liveOffers.map((offer, index) => (
          <article
            className={`offer-card ${index % 2 === 1 ? "reverse" : ""}`}
            key={offer.id}
          >
            <div className="offer-image-wrap">
              <img src={resolveImageUrl(offer.imageUrl)} alt={offer.name} className="offer-image" />
            </div>
            <div className="offer-info">
              <span className="offer-badge">Save {offer.discount}%</span>
              <h3>{offer.name}</h3>
              <p className="offer-description">{offer.description}</p>
              <p className="offer-validity">Valid till {offer.validTill}</p>
              <button type="button" className="offer-btn" onClick={() => handleBook(offer)}>
                Book This Offer
              </button>
            </div>
          </article>
        ))}
      </section>

      <section className="offers-cta">
        <div className="offers-cta-content">
          <h2>Want offers delivered to your inbox?</h2>
          <p>
            Subscribe to hear about new packages, seasonal rates, and member-only deals first.
          </p>
          <a href="#" className="offers-cta-btn">
            Subscribe Now
          </a>
        </div>
      </section>
    </div>
  );
};

export default Offers;