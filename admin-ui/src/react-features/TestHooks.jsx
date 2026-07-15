import React, { useEffect, useMemo, useReducer, useRef, useState } from "react";

const mockProducts = [
  {
    id: 1,
    name: "Wireless Mouse",
    category: "Electronics",
    price: 29.99,
    rating: 4.5,
  },
  {
    id: 2,
    name: "Leather Wallet",
    category: "Accessories",
    price: 45.0,
    rating: 4.2,
  },
  {
    id: 3,
    name: "Running Shoes",
    category: "Apparel",
    price: 89.99,
    rating: 4.8,
  },
  {
    id: 4,
    name: "Mechanical Keyboard",
    category: "Electronics",
    price: 120.0,
    rating: 4.7,
  },
  {
    id: 5,
    name: "Water Bottle",
    category: "Fitness",
    price: 15.99,
    rating: 4.1,
  },
  { id: 6, name: "Coffee Mug", category: "Kitchen", price: 12.5, rating: 4.4 },
  {
    id: 7,
    name: "Bluetooth Speaker",
    category: "Electronics",
    price: 59.99,
    rating: 4.6,
  },
  { id: 8, name: "Yoga Mat", category: "Fitness", price: 35.0, rating: 4.3 },
  { id: 9, name: "Desk Lamp", category: "Home", price: 24.99, rating: 4.0 },
  {
    id: 10,
    name: "Travel Backpack",
    category: "Accessories",
    price: 75.0,
    rating: 4.9,
  },
];

const TestHooks = () => {
  const [count, setCount] = useState(0);
  const [products, setProducts] = useState(mockProducts);
  const [minPrice, setMinPrice] = useState(0);
  const [minRating, setMinRating] = useState(0);
  const inputRef = useRef(0);

  const countref = useRef(0);

  // for use reducer example

  const initialState = {
    login: false,
    loginCount: 0,
    logoutCount: 0,
    isLoading: false,
    message: "",
    user: null,
  };

  const loginReducer = (state, action) => {

    console.log(state);
    

    switch (action.type) {
      case "login":
        console.log("within login");
        
        return {
          ...state,
          loginCount: state.loginCount + 1,
          login: true,
          isLoading: false,
          message: action.message,
          user: action.payload,
        };
      case "logout":

        console.log("within logout");
        return {
          ...state,
          logoutCount: state.logoutCount + 1,
          login: false,
          isLoading: false,
          message: action.message,
          user: null,
        };
      default:
        throw new Error();
    }
  };

  const [state, dispatch] = useReducer(loginReducer, initialState);

  console.log("TestHooks rendered " + inputRef.current);

  useEffect(() => {
    countref.current++;
    console.log("countref useEffect called " + countref.current);
  }, [inputRef.current]);

  const filteredProducts = useMemo(() => {
    console.log("Filtering products...");
    return products.filter(
      (product) => product.price >= minPrice && product.rating >= minRating,
    );
  }, [products, minPrice, minRating]);

  return (
    <>
      <div>TestHooks</div>

      <div>
        Dispatcher Example: <br />
        <button
          onClick={() => {
            dispatch({
              type: "login",
              payload: { username: "john", password: "pass@123" },
              message: "Login successful!",
            });
          }}
        >
          Login
        </button>
        <button
          onClick={() => {
            dispatch({ type: "logout", message: "Logout successful!" });
          }}
        >
          Logout
        </button>
      </div>

      <br />
      <br />
      <div>
        <p>Login Count: {state.loginCount}</p>
        <p>Logout Count: {state.logoutCount}</p>
        <p>Is Logged In: {state.login ? "Yes" : "No"}</p>
        <p>Message: {state.message}</p>
      </div>

      <br />
      <br />

      <p>Count: {count}</p>
      <button onClick={() => setCount((prev) => prev + 1)}>Increment</button>
      <button onClick={() => setCount((prev) => (prev - 1 < 0 ? 0 : prev - 1))}>
        Decrement
      </button>
      <br />
      <br />
      <br />
      <div>
        {/* <input ref={inputRef} placeholder="Type something..." /> */}

        <button className="danger-button" onClick={() => inputRef.current++}>
          Focus Input
        </button>
        <br />
        <br />
        <br />

        <button
          onClick={() =>
            setMinRating((prev) => {
              const next = (prev * 10 + 1) / 10;
              return next > 5 ? 5 : next;
            })
          }
        >
          rating increment
        </button>
        <button
          onClick={() =>
            setMinRating((prev) => {
              const next = (prev * 10 - 1) / 10;
              return next < 0 ? 0 : next;
            })
          }
        >
          rating decrement
        </button>

        <br />
        <br />
        <br />
        <button onClick={() => setMinPrice((prev) => prev + 10)}>
          amount increment
        </button>
        <button
          onClick={() => setMinPrice((prev) => (prev - 10 < 0 ? 0 : prev - 10))}
        >
          amount decrement
        </button>

        <p>
          minPrice: {minPrice}, minRating: {minRating}
        </p>

        <div style={{ display: "flex", flexDirection: "column", gap: "12px" }}>
          {filteredProducts.map((product) => (
            <div
              key={product.id}
              style={{
                border: "1px solid #ddd",
                padding: "12px",
                borderRadius: "6px",
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
              }}
            >
              <div>
                <strong style={{ fontSize: "16px" }}>{product.name}</strong>
                <div
                  style={{ color: "#666", fontSize: "14px", marginTop: "4px" }}
                >
                  {product.category} • ⭐ {product.rating}
                </div>
              </div>
              <div
                style={{
                  fontWeight: "bold",
                  fontSize: "16px",
                  color: "#0070f3",
                }}
              >
                ${product.price.toFixed(2)}
              </div>
            </div>
          ))}
        </div>
      </div>
    </>
  );
};

export default TestHooks;
