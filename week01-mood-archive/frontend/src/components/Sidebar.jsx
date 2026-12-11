import { Link } from "react-router-dom"
import { House, SquarePlusCorner } from "lucide-react";
import "../styles/Sidebar.css"

const Sidebar = () => {
    return (
        <aside className="sidebar">
            <div className="sidebar-logo">
                M
            </div>

            <Link
                to={"/"}
                className="sidebar-link"
                aria-label="Home"
                >
                <House size={30} strokeWidth={2} />
            </Link>
            <Link
                to={"/posts/new"}
                className="sidebar-link"
                aria-label="Create a Post"
            >
                <SquarePlusCorner  size={30} />
            </Link>
        </aside>
        
    )
}

export default Sidebar
