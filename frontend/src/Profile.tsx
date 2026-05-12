import Cookies from "js-cookie";

export const Profile = () => {
    const username = Cookies.get("username");

    return (
        <>
        <div>Username: {username}</div>
        <div>Password: </div>
        </>
    );
}