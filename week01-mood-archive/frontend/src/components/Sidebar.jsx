import { NavLink } from "react-router-dom"
import { House, SquarePlusCorner } from "lucide-react";
import "../styles/Sidebar.css"

const Sidebar = () => {
    return (
        <aside className="sidebar">
            <img 
                className="sidebar-logo"
                src="/favicon.svg" 
                alt="Mood Archive" 
            
            />

            <NavLink
                to={"/"}
                className={({ isActive }) => (isActive  ? "sidebar-link active" : "sidebar-link")}
                aria-label="Home"
                >
                <House size={24} strokeWidth={2} />
            </NavLink>
            <NavLink
                to={"/posts/new"}
                className={({ isActive }) => (isActive ? "sidebar-link active" : "sidebar-link")}
                aria-label="Create a Post"
            >
                <SquarePlusCorner  size={24} strokeWidth={2} />
            </NavLink>
        </aside>
        
    )
}

export default Sidebar
