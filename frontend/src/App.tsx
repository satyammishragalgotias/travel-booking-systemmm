import { useState } from "react";
import {
  Search,
  MapPin,
  CalendarDays,
  Users,
  Compass,
  ArrowRight,
  Menu,
  Globe,
  ShieldCheck,
  Headphones,
} from "lucide-react";
import "./App.css";

const destinations = [
  {
    name: "Bali",
    country: "Indonesia",
    price: 24999,
    image:
      "https://images.unsplash.com/photo-1537996194471-e657df975ab4?auto=format&fit=crop&w=900&q=80",
  },
  {
    name: "Swiss Alps",
    country: "Switzerland",
    price: 69999,
    image:
      "https://images.unsplash.com/photo-1531366936337-7c912a4589a7?auto=format&fit=crop&w=900&q=80",
  },
  {
    name: "Maldives",
    country: "Indian Ocean",
    price: 45999,
    image:
      "https://images.unsplash.com/photo-1514282401047-d79a71a590e8?auto=format&fit=crop&w=900&q=80",
  },
];

const packages = [
  {
    title: "Tropical Bali Escape",
    location: "Bali, Indonesia",
    days: "5 days / 4 nights",
    price: 24999,
    image: destinations[0].image,
    tag: "BEST SELLER",
  },
  {
    title: "Alpine Adventure",
    location: "Swiss Alps, Switzerland",
    days: "7 days / 6 nights",
    price: 69999,
    image: destinations[1].image,
    tag: "POPULAR",
  },
  {
    title: "Maldives Island Retreat",
    location: "Maldives",
    days: "4 days / 3 nights",
    price: 45999,
    image: destinations[2].image,
    tag: "LUXURY",
  },
];

const money = (amount: number) =>
  new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: "INR",
    maximumFractionDigits: 0,
  }).format(amount);

function App() {
  const [destination, setDestination] = useState("");
  const [travelDate, setTravelDate] = useState("");
  const [travelers, setTravelers] = useState("2");
  const [mobileMenu, setMobileMenu] = useState(false);
  const [searchMessage, setSearchMessage] = useState("");

  const filteredPackages = packages.filter((item) => {
    const query = destination.trim().toLowerCase();
    return (
      !query ||
      item.title.toLowerCase().includes(query) ||
      item.location.toLowerCase().includes(query)
    );
  });

  function handleSearch() {
    setSearchMessage(
      filteredPackages.length
        ? `Found ${filteredPackages.length} package(s)${
            travelDate ? ` for ${travelDate}` : ""
          } for ${travelers} traveler(s).`
        : "No matching packages found. Try Bali, Maldives, or Switzerland."
    );

    document
      .getElementById("packages")
      ?.scrollIntoView({ behavior: "smooth" });
  }

  return (
    <div className="app">
      <header className="navbar">
        <a className="brand" href="#" aria-label="Wanderly home">
          <span className="brand-icon">
            <Compass size={25} />
          </span>
          <span>Wanderly<span className="brand-dot">.</span></span>
        </a>

        <button
          className="mobile-toggle"
          onClick={() => setMobileMenu(!mobileMenu)}
          aria-label="Toggle navigation"
        >
          <Menu />
        </button>

        <nav className={mobileMenu ? "nav-links open" : "nav-links"}>
          <a href="#destinations" onClick={() => setMobileMenu(false)}>
            Destinations
          </a>
          <a href="#packages" onClick={() => setMobileMenu(false)}>
            Tour packages
          </a>
          <a href="#why-us" onClick={() => setMobileMenu(false)}>
            About us
          </a>
        </nav>

        <a className="nav-cta" href="#packages">
          Explore trips <ArrowRight size={16} />
        </a>
      </header>

      <main>
        <section className="hero">
          <div className="hero-image" />
          <div className="hero-overlay" />

          <div className="hero-content">
            <div className="eyebrow">
              <Globe size={15} /> YOUR NEXT ADVENTURE STARTS HERE
            </div>

            <h1>
              The world is
              <br />
              <span>waiting for you.</span>
            </h1>

            <p>
              Discover incredible places, unforgettable experiences,
              and journeys worth remembering.
            </p>

            <div className="search-panel">
              <label className="search-field">
                <MapPin size={20} />
                <span>
                  <span className="field-label">Where to?</span>
                  <input
                    value={destination}
                    onChange={(event) => setDestination(event.target.value)}
                    placeholder="Search destinations"
                  />
                </span>
              </label>

              <label className="search-field">
                <CalendarDays size={20} />
                <span>
                  <span className="field-label">When?</span>
                  <input
                    type="date"
                    value={travelDate}
                    min={new Date().toISOString().split("T")[0]}
                    onChange={(event) => setTravelDate(event.target.value)}
                  />
                </span>
              </label>

              <label className="search-field">
                <Users size={20} />
                <span>
                  <span className="field-label">Travelers</span>
                  <select
                    value={travelers}
                    onChange={(event) => setTravelers(event.target.value)}
                  >
                    <option value="1">1 traveler</option>
                    <option value="2">2 travelers</option>
                    <option value="3">3 travelers</option>
                    <option value="4">4 travelers</option>
                    <option value="5">5 travelers</option>
                    <option value="6">6 travelers</option>
                  </select>
                </span>
              </label>

              <button className="search-button" onClick={handleSearch}>
                <Search size={19} /> Search
              </button>
            </div>
          </div>

          <div className="hero-note">
            <span className="note-dot" />
            Handpicked journeys. Memories that last forever.
          </div>
        </section>

        <section className="destinations section" id="destinations">
          <div className="section-heading">
            <div>
              <span className="section-kicker">EXPLORE THE WORLD</span>
              <h2>Places you'll fall in love with</h2>
              <p>Extraordinary destinations for your next getaway.</p>
            </div>
            <a className="text-link" href="#packages">
              View all trips <ArrowRight size={17} />
            </a>
          </div>

          <div className="destination-grid">
            {destinations.map((item) => (
              <button
                className="destination-card"
                key={item.name}
                onClick={() => {
                  setDestination(item.name);
                  document
                    .getElementById("packages")
                    ?.scrollIntoView({ behavior: "smooth" });
                }}
              >
                <img src={item.image} alt={item.name} />
                <span className="destination-shade" />
                <span className="destination-info">
                  <span className="destination-country">{item.country}</span>
                  <span className="destination-name">{item.name}</span>
                  <span className="destination-price">
                    From {money(item.price)}
                  </span>
                </span>
                <span className="destination-arrow">
                  <ArrowRight size={18} />
                </span>
              </button>
            ))}
          </div>
        </section>

        <section className="packages section" id="packages">
          <div className="section-heading">
            <div>
              <span className="section-kicker">MADE FOR YOU</span>
              <h2>Popular tour packages</h2>
              <p>Beautifully planned trips, without the planning stress.</p>
            </div>
          </div>

          {searchMessage && (
            <div className="search-message" role="status">
              {searchMessage}
              <button
                onClick={() => {
                  setDestination("");
                  setSearchMessage("");
                }}
              >
                Clear search
              </button>
            </div>
          )}

          <div className="package-grid">
            {filteredPackages.map((item) => (
              <article className="package-card" key={item.title}>
                <div className="package-image">
                  <img src={item.image} alt={item.location} />
                  <span className="package-tag">{item.tag}</span>
                </div>
                <div className="package-body">
                  <span className="package-location">
                    <MapPin size={15} /> {item.location}
                  </span>
                  <h3>{item.title}</h3>
                  <div className="package-duration">
                    <CalendarDays size={16} /> {item.days}
                  </div>
                  <div className="package-footer">
                    <span>
                      <small>Starting from</small>
                      <strong>{money(item.price)}</strong>
                      <small>per person</small>
                    </span>
                    <button
                      className="package-button"
                      onClick={() =>
                        alert(
                          `${item.title}\n${item.days}\nStarting from ${money(item.price)} per person.\n\nOnline booking will be enabled when we connect the backend.`
                        )
                      }
                    >
                      View trip <ArrowRight size={16} />
                    </button>
                  </div>
                </div>
              </article>
            ))}
          </div>

          {filteredPackages.length === 0 && (
            <div className="empty-state">
              <Compass size={36} />
              <h3>No trips found</h3>
              <p>Try searching for Bali, Maldives, or Switzerland.</p>
            </div>
          )}
        </section>

        <section className="why-us section" id="why-us">
          <div className="why-intro">
            <span className="section-kicker">THE WANDERLY DIFFERENCE</span>
            <h2>Travel better.<br />Worry less.</h2>
            <p>
              We make every step of your journey feel effortless,
              from your first search to your journey home.
            </p>
          </div>

          <div className="benefit">
            <ShieldCheck size={29} />
            <h3>Trusted bookings</h3>
            <p>Transparent pricing and a carefully planned booking experience.</p>
          </div>

          <div className="benefit">
            <Compass size={29} />
            <h3>Curated experiences</h3>
            <p>Discover memorable journeys picked for curious travelers.</p>
          </div>

          <div className="benefit">
            <Headphones size={29} />
            <h3>Here to help</h3>
            <p>Support throughout your planning and travel experience.</p>
          </div>
        </section>

        <section className="closing-cta">
          <div>
            <span className="section-kicker">YOUR NEXT CHAPTER AWAITS</span>
            <h2>Some places change you.</h2>
            <p>Find the journey that stays with you long after you return.</p>
          </div>
          <a className="closing-button" href="#destinations">
            Find your destination <ArrowRight size={17} />
          </a>
        </section>
      </main>

      <footer className="footer">
        <a className="brand footer-brand" href="#">
          <Compass size={24} /> Wanderly<span className="brand-dot">.</span>
        </a>
        <p>Made for the love of discovery.</p>
        <span>© {new Date().getFullYear()} Wanderly Travel. Demo project.</span>
      </footer>
    </div>
  );
}

export default App;