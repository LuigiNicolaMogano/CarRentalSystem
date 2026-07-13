import { createContext, useContext, useEffect, useState, ReactNode } from "react";
import {userManagement_url} from "../GlobalVariables.ts";
import {getCookieValue} from "../utils/authentication/cookiesFunc.ts";

type User = Record<string, null> | null;

const UserContext = createContext<User>(null);
export const useUser = () => useContext(UserContext);

export const AuthProvider = ({ children }: { children: ReactNode }) => {
    const [me, setMe] = useState<User>(null);

    useEffect(() => {
        fetch('/me', {
            method: "GET",
            credentials: "include"
        })
            .then(async res => {
                const data = await res.json();

                if (!res.ok || data.error) {
                    console.error('Login failed', data);
                    return;
                }

                console.log('User logged in:', data);

                if (data.role === 'CUSTOMER') {
                    try {

                        const userResponse = await fetch(`${userManagement_url}customers/profile`, {
                            method: 'GET',
                            credentials: 'include',
                            headers: {
                                'Authorization': `Bearer ${data.csrf}`,
                                'Content-Type': 'application/json',
                            }
                        });


                        if (!userResponse.ok) {
                            console.log('User profile not found. Synchronizing users: creating a new one in the local DB...');
                            const body = JSON.stringify({
                                firstName: data.userInfo.givenName || `Customer${Math.floor(Math.random() * 100000)}`,
                                lastName: data.userInfo.familyName || `Customer${Math.floor(Math.random() * 100000)}`,
                                email: data.userInfo.email || "mario.rossi@example.com",
                                phone: data.userInfo.phoneNumber ?? "0000000000",
                                birthDate: data.userInfo.birthdate ?? "1990-01-01",
                                preferences: "",
                                eligibility: true,
                                reliabilityScore: 5.0,
                            })

                            const createResponse = await fetch(`${userManagement_url}customers/`, {
                                method: 'POST',
                                credentials: 'include',
                                headers: {
                                    'X-XSRF-TOKEN': getCookieValue('XSRF-TOKEN') || '',
                                    'Content-Type': 'application/json',
                                },
                                body: body
                            });

                            if (!createResponse.ok) {
                                console.error('Failed to create user profile in local DB');
                                setMe(data);
                                return;
                            }

                            const createdProfile = await createResponse.json();
                            setMe({ ...data, userId: createdProfile.id });
                            return;
                        }

                        const profileData = await userResponse.json();
                        setMe({ ...data, userId: profileData.id });

                    } catch (err) {
                        console.error('Error fetching or creating user profile:', err);
                        setMe(data);
                    }
                } else {
                    setMe(data);
                }
            })
            .catch(err => {
                console.error('Request error:', err);
            });
    }, []);


    return <UserContext.Provider value={me}>{children}</UserContext.Provider>;
};
